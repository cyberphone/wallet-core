package request_decode;

public class Verify {

    static int start;
    static String getArgument(String[] args) {
        String arg = args[0];
        start = arg.indexOf(":\n", start);
        if (start < 0) {
            throw new RuntimeException("Position error");
        }
        int end = arg.indexOf(":\n", start += 2) - 2;
        if (end > 0) {
            while (arg.charAt(end) != '\n') {
                end--;
            }
        } else {
            end = arg.length();
        }
        String result = arg.substring(start, end);
//        System.out.println("#" + result + "#");
        start = end;
        return result;
    }

    public static void main(String[] args) {
        if (!getArgument(args).equals("600.00")) {
            throw new RuntimeException();            
        }
        if (!getArgument(args).equals(
            "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ")) {
            throw new RuntimeException();            
        }
    }
}
