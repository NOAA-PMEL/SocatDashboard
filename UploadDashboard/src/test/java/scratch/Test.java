package scratch;

public class Test {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		// TODO Auto-generated method stub

        long longTime = System.currentTimeMillis();
        double d = (double)longTime;
        long longDouble = (long)d;
        System.out.println("lval:"+longTime + ", dd:"+d + " longD:" + longDouble);
	}

}
