package example;

import java.nio.charset.StandardCharsets;

public final class CheckoutService {
  private final InfraiClient infrai;

  public CheckoutService(InfraiClient infrai) { this.infrai = infrai; }

  public String checkout(String tenantId, String orderId, String receiptText) throws Exception {
    String bucket = "tenant-" + tenantId.toLowerCase().replaceAll("[^a-z0-9-]", "-");
    // capability: storage.bucket.create
    infrai.createBucket(bucket);
    String key = "receipts/" + orderId + ".txt";
    infrai.putObject(bucket, key, "text/plain", receiptText.getBytes(StandardCharsets.UTF_8));
    // The storage handoff is the durable receipt; the returned state is safe to publish to a queue.
    return "FULFILLMENT_QUEUED tenant=" + tenantId + " order=" + orderId + " receipt=" + key;
  }
}
