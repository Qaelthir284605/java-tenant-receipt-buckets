package example;

public final class ReceiptServiceApplication {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("INFRAI_API_KEY");
    if (key == null || key.isBlank()) throw new IllegalStateException("Set INFRAI_API_KEY first");
    String tenant = args.length > 0 ? args[0] : "acme-payments";
    String order = args.length > 1 ? args[1] : "order-1001";
    CheckoutService service = new CheckoutService(new InfraiClient(key));
    System.out.println(service.checkout(tenant, order, "order=" + order + "\nstatus=paid\n"));
  }
}
