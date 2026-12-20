package example;

public final class CheckoutServiceTest {
  static final class FakeClient extends InfraiClient {
    FakeClient() { super("test"); }
    @Override public String createBucket(String name) { return "{\"ok\":true}"; }
    @Override public String putObject(String b, String k, String c, byte[] d) { return "{\"ok\":true}"; }
  }
  public static void main(String[] args) throws Exception {
    String result = new CheckoutService(new FakeClient()).checkout("Tenant A", "o-7", "paid");
    if (!result.startsWith("FULFILLMENT_QUEUED tenant=Tenant A")) throw new AssertionError(result);
    System.out.println("checkout decision: " + result);
  }
}
