public class TestGC {

    public static void main(String[] args) {

        GCAnalyzer analyzer = new GCAnalyzer();

        System.out.println("===== LeakWatch GC Test =====");

        System.out.println("GC Collection Count: "
                + analyzer.getCollectionCount());

        System.out.println("GC Collection Time: "
                + analyzer.getCollectionTime() + " ms");

        System.out.println("GC Status: "
                + analyzer.getGCStatus());
    }
}