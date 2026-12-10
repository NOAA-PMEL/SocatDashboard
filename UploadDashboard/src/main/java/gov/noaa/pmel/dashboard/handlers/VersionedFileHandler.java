/**
 *
 */
package gov.noaa.pmel.dashboard.handlers;

import org.tmatesoft.svn.core.SVNDepth;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.wc.SVNClientManager;
import org.tmatesoft.svn.core.wc.SVNStatus;
import org.tmatesoft.svn.core.wc.SVNStatusType;
import org.tmatesoft.svn.core.wc.SVNWCUtil;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Abstract file handler for dealing with subversion version control of the files contained within the directory.
 *
 * @author Karl Smith
 */
public class VersionedFileHandler {

    // Check every 15 seconds
    private static final long MILLISECONDS_CHECK_INTERVAL = 15 * 1000L;
    // Keep working while less than 3 seconds have passed
    private static final long MILLISECONDS_WORK_INTERVAL = 3 * 1000L;

    // Lock object to serialize ALL access to SVNClientManager (which is not thread-safe)
    private static final Object SVN_LOCK = new Object();

    volatile File filesDir;
    private SVNClientManager svnManager;
    private Timer commitTimer;
    private ArrayDeque<File[]> filesToCommit;
    private ArrayDeque<File> parentToUpdate;
    private ArrayDeque<String> commitMessage;

    /**
     * Handles version control for files under the given working copy directory.
     * Currently, only configured for SVN version control.
     *
     * @param filesDirName
     *         name of the working copy directory
     * @param svnUsername
     *         username for SVN authentication; if null, the directory is not checked
     *         for version control and no version control is performed
     * @param svnPassword
     *         password for SVN authentication
     *
     * @throws IllegalArgumentException
     *         if the specified directory does not exist, is not a directory or is not under version control
     */
    VersionedFileHandler(String filesDirName, String svnUsername, String svnPassword) throws IllegalArgumentException {
        filesDir = new File(filesDirName);
        // Check that this is a directory under version control
        if ( !filesDir.isDirectory() )
            throw new IllegalArgumentException(filesDirName + " is not a directory");
        if ( svnUsername == null ) {
            // Ordinary directory - not actually version-controlled
            svnManager = null;
            commitTimer = null;
            filesToCommit = null;
            parentToUpdate = null;
            commitMessage = null;
        }
        else {
            // Version-controlled directory
            if ( !SVNWCUtil.isVersionedDirectory(filesDir) ) {
                System.err.println("******* WARNING *******: " + filesDirName + " is not under version control");
            }
            // Create the version control manager with the provided credentials
            svnManager = SVNClientManager.newInstance(
                    SVNWCUtil.createDefaultOptions(true), svnUsername, svnPassword);
            filesToCommit = new ArrayDeque<File[]>();
            parentToUpdate = new ArrayDeque<File>();
            commitMessage = new ArrayDeque<String>();
            watchCommitQueue();
        }
    }

    /**
     * Adds files to queue of files to be committed.
     *
     * @param commitFiles
     *         files to be committed
     * @param parent
     *         parent directory to be updated after the commit
     * @param message
     *         message to accompany the commit
     */
    private void addFilesToCommit(File[] commitFiles, File parent, String message) {
        if ( (filesToCommit == null) || (parentToUpdate == null) || (commitMessage == null) )
            throw new NullPointerException(
                    "addFilesToCommit called for VersionedFileHandler that is not version controlled");
        synchronized (filesToCommit) {
            filesToCommit.addLast(commitFiles);
            parentToUpdate.addLast(parent);
            commitMessage.addLast(message);
        }
    }

    // File to write commit command to - when not actually performing the commits
    private static final String SVN_COMMIT_COMMANDS_FILENAME = "svn_commit_commands.sh";

    /**
     * Periodically checks the queue of files to be committed, and commits any files present. Stops when filesDir is
     * set to null.
     */
    private void watchCommitQueue() {
        if ( (filesToCommit == null) || (parentToUpdate == null) || (commitMessage == null) )
            throw new NullPointerException(
                    "watchCommitQueue called for VersionedFileHandler that is not version controlled");
        commitTimer = new Timer(true);
        commitTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                File[] commitFiles;
                File parent;
                String message;
                long startTime = System.currentTimeMillis();
                do {
                    synchronized (filesToCommit) {
                        commitFiles = filesToCommit.pollFirst();
                        parent = parentToUpdate.pollFirst();
                        message = commitMessage.pollFirst();
                    }
                    if ( commitFiles != null ) {
                        File currentDir = filesDir;
                        if ( (currentDir != null) && (parent != null) && (message != null) ) {
                            synchronized (SVN_LOCK) {
                                try (PrintWriter cmdsWriter = new PrintWriter(new FileWriter(
                                        new File(currentDir, SVN_COMMIT_COMMANDS_FILENAME), true))) {
                                    // Escape double quotes in commit message to avoid breaking shell command
                                    String safeMessage = message.replace("\"", "\\\"");
                                    cmdsWriter.print("svn commit --depth=empty -m \"" + safeMessage + "\"");
                                    for (File svnfile : commitFiles) {
                                        cmdsWriter.print(" " + svnfile.getPath());
                                    }
                                    cmdsWriter.println();
                                    cmdsWriter.println("svn update --depth=infinity " + parent.getPath());
                                } catch ( Exception ex ) {
                                    System.err.println(new Date() + " ERROR writing to " +
                                            SVN_COMMIT_COMMANDS_FILENAME + ": " + ex.getMessage());
                                    ex.printStackTrace(System.err);
                                }
                            }
                        }
                        if ( (System.currentTimeMillis() - startTime) > MILLISECONDS_WORK_INTERVAL )
                            break;
                    }
                } while ( commitFiles != null );
                // Check if this VersionedFileHandler is no longer needed
                if ( (filesDir == null) && (commitFiles == null) ) {
                    cancel();
                }
            }
        }, MILLISECONDS_CHECK_INTERVAL, MILLISECONDS_CHECK_INTERVAL);
    }

    /**
     * Marks that this file handler should perform any outstanding commits, terminate the timer,
     * and dispose of the SVNClientManager to release wc.db file descriptors.
     */
    public void shutdown() {
        filesDir = null;
        if ( commitTimer != null ) {
            commitTimer.cancel();
            commitTimer = null;
        }
        synchronized (SVN_LOCK) {
            if ( svnManager != null ) {
                svnManager.dispose();
                svnManager = null;
            }
        }
    }

    /**
     * Commits the working copy file to version control. If the file is not currently under version control, it is
     * added.
     *
     * @param wcfile
     *         working copy file to add, if needed, and commit in version control
     * @param message
     *         the commit message to use
     *
     * @throws SVNException
     *         if the version control engine throws one
     */
    void commitVersion(File wcfile, String message) throws SVNException {
        if ( (filesToCommit == null) || (parentToUpdate == null) || (commitMessage == null) )
            throw new NullPointerException(
                    "commitVersion called for VersionedFileHandler that is not version controlled");

        synchronized (SVN_LOCK) {
            if ( svnManager == null ) {
                throw new IllegalStateException("SVNClientManager has been shut down");
            }
            boolean needsAdd = false;
            try {
                SVNStatus status = svnManager.getStatusClient()
                                             .doStatus(wcfile, false);
                SVNStatusType contentsStatus = status.getContentsStatus();
                if ( (contentsStatus == SVNStatusType.STATUS_UNVERSIONED) ||
                        (contentsStatus == SVNStatusType.STATUS_DELETED) ||
                        (contentsStatus == SVNStatusType.STATUS_NONE) )
                    needsAdd = true;
            } catch ( SVNException ex ) {
                // At this point, assume the parent directory is not version controlled
                needsAdd = true;
            }

            if ( needsAdd ) {
                // Add the file (force), and any unversioned directories in its path, to version control
                svnManager.getWCClient()
                          .doAdd(wcfile, true, false, false, SVNDepth.EMPTY, false, true);
            }

            // Get the list of directories, as well as the file, that need to be committed
            ArrayDeque<File> commitFiles = new ArrayDeque<File>();
            commitFiles.push(wcfile);
            // Work down the directory tree until we fall out
            // or find an unchanged directory
            File parent = wcfile;
            for (File currFile = wcfile.getParentFile(); currFile != null; currFile = currFile.getParentFile()) {
                SVNStatus status;
                try {
                    status = svnManager.getStatusClient().doStatus(currFile, false);
                } catch ( SVNException ex ) {
                    // Probably outside the working copy
                    break;
                }
                SVNStatusType statType = status.getContentsStatus();
                if ( (statType == SVNStatusType.STATUS_ADDED) ||
                        (statType == SVNStatusType.STATUS_MODIFIED) ||
                        (statType == SVNStatusType.STATUS_REPLACED) ) {
                    commitFiles.push(currFile);
                    parent = currFile;
                }
                else if ( statType == SVNStatusType.STATUS_NORMAL ) {
                    // An unmodified directory under version control
                    parent = currFile;
                    break;
                }
                else {
                    // A directory outside version control
                    break;
                }
            }
            // schedule committing the changes
            addFilesToCommit(commitFiles.toArray(new File[commitFiles.size()]), parent, message);
        }
    }

    /**
     * Moves a working copy file.
     *
     * @param oldWcFile
     *         existing working copy file to move
     * @param newWcFile
     *         new name and location for the file; the parent directory must exist but does not need to be under version
     *         control (will be added if not)
     * @param message
     *         commit message for this move
     *
     * @throws SVNException
     *         if the version control engine throws one
     */
    void moveVersionedFile(File oldWcFile, File newWcFile, String message) throws SVNException {
        if ( (filesToCommit == null) || (parentToUpdate == null) || (commitMessage == null) )
            throw new NullPointerException(
                    "moveVersionedFile called for VersionedFileHandler that is not version controlled");

        synchronized (SVN_LOCK) {
            if ( svnManager == null ) {
                throw new IllegalStateException("SVNClientManager has been shut down");
            }
            // Make sure the parent directory of the new file is under version control
            File parent = newWcFile.getParentFile();
            boolean needsAdd = false;
            try {
                SVNStatus status = svnManager.getStatusClient()
                                             .doStatus(parent, false);
                SVNStatusType contentsStatus = status.getContentsStatus();
                if ( (contentsStatus == SVNStatusType.STATUS_UNVERSIONED) ||
                        (contentsStatus == SVNStatusType.STATUS_DELETED) ||
                        (contentsStatus == SVNStatusType.STATUS_NONE) )
                    needsAdd = true;
            } catch ( SVNException ex ) {
                // At this point, assume the parent directory is not version controlled
                needsAdd = true;
            }
            if ( needsAdd ) {
                // Add the file (force), and any unversioned directories in its path, to version control
                svnManager.getWCClient()
                          .doAdd(parent, true, false, false, SVNDepth.EMPTY, false, true);
            }
            // Move the old file to the new location
            svnManager.getMoveClient().doMove(oldWcFile, newWcFile);

            // Get the list of directories, as well as the file, that need to be committed
            ArrayDeque<File> commitFiles = new ArrayDeque<File>();
            commitFiles.push(oldWcFile);
            commitFiles.push(newWcFile);
            // Work down the directory tree until we fall out
            // or find an unchanged directory
            for (File currFile = newWcFile.getParentFile(); currFile != null; currFile = currFile.getParentFile()) {
                SVNStatus status;
                try {
                    status = svnManager.getStatusClient().doStatus(currFile, false);
                } catch ( SVNException ex ) {
                    // Probably outside the working copy
                    break;
                }
                SVNStatusType statType = status.getContentsStatus();
                if ( (statType == SVNStatusType.STATUS_ADDED) ||
                        (statType == SVNStatusType.STATUS_MODIFIED) ||
                        (statType == SVNStatusType.STATUS_REPLACED) ) {
                    commitFiles.push(currFile);
                    parent = currFile;
                }
                else if ( statType == SVNStatusType.STATUS_NORMAL ) {
                    // An unmodified directory under version control
                    parent = currFile;
                    break;
                }
                else {
                    // A directory outside version control
                    break;
                }
            }
            // schedule committing the changes
            addFilesToCommit(commitFiles.toArray(new File[commitFiles.size()]), parent, message);
        }
    }

    /**
     * Deletes the given file from both the working copy directory as well as from version control.
     *
     * @param wcFile
     *         working copy file to delete
     * @param message
     *         commit message to use for this deletion
     *
     * @throws SVNException
     *         if deleting the file or committing the deletion throws one
     */
    void deleteVersionedFile(File wcFile, String message) throws SVNException {
        if ( (filesToCommit == null) || (parentToUpdate == null) || (commitMessage == null) )
            throw new NullPointerException(
                    "deleteVersionedFile called for VersionedFileHandler that is not version controlled");

        synchronized (SVN_LOCK) {
            if ( svnManager == null ) {
                throw new IllegalStateException("SVNClientManager has been shut down");
            }
            // Delete the file (force) from the working directory and version control
            svnManager.getWCClient().doDelete(wcFile, true, true, false);
            // schedule committing the changes
            addFilesToCommit(new File[] { wcFile }, wcFile.getParentFile(), message);
        }
    }

}

