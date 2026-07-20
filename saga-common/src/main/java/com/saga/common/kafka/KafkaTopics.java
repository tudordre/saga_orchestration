package com.saga.common.kafka;

public final class KafkaTopics {

    public static final String ORDER_CREATED = "order.created";
    public static final String CMD_ORDER_COMPLETE = "cmd.order.complete";
    public static final String CMD_ORDER_CANCEL = "cmd.order.cancel";

    public static final String CMD_PAYMENT_PROCESS = "cmd.payment.process";
    public static final String CMD_PAYMENT_REFUND = "cmd.payment.refund";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";
    public static final String PAYMENT_REFUNDED = "payment.refunded";

    public static final String CMD_INVENTORY_RESERVE = "cmd.inventory.reserve";
    public static final String CMD_INVENTORY_RELEASE = "cmd.inventory.release";
    public static final String INVENTORY_RESERVED = "inventory.reserved";
    public static final String INVENTORY_FAILED = "inventory.failed";
    public static final String INVENTORY_RELEASED = "inventory.released";

    public static final String CMD_SHIPPING_CREATE = "cmd.shipping.create";
    public static final String SHIPPING_CREATED = "shipping.created";
    public static final String SHIPPING_FAILED = "shipping.failed";

    private KafkaTopics() {
    }
}
