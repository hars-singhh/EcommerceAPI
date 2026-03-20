package E_Commerce_website.E_commerce.util;

public enum OrderStatus {

    // Normal flow
    IN_PROGRESS(1, "In Progress"),
    ORDER_RECEIVED(2, "Order Received"),
    PRODUCT_PACKED(3, "Product Packed"),
    OUT_FOR_DELIVERY(4, "Out for Delivery"),
    DELIVERED(5, "Delivered"),
    CANCEL(6, "Cancelled"),
    SUCCESS(7, "Success"),

    // Replace flow
    REPLACE_REQUEST_REJECTED(8, "Replace Request Rejected"),
    REPLACE_OLD_ORDER_RECEIVED(9, "Old Order Received"),
    NEW_ORDER_PACKED(10, "New Order Packed"),
    REPLACE_OUT_FOR_DELIVERY(11, "Out for Delivery"),
    REPLACE_DELIVERED(12, "Delivered"),

    // Return flow
    RETURN_REQUEST_REJECTED(13, "Return Request Rejected"),
    RETURN_OLD_ORDER_RECEIVED(14, "Old Order Received");

    private final Integer id;
    private final String name;

    private OrderStatus(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // ✅ Utility method to fetch status by ID
    public static OrderStatus fromId(Integer id) {
        for (OrderStatus status : values()) {
            if (status.getId().equals(id)) {
                return status;
            }
        }
        return null;
    }
}
