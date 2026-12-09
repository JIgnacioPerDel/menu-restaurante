package com.menurestaurante.model;

/** Lo que pide el cliente desde la mesa sin hacer un pedido. */
public enum ServiceCallType {
    /** Que se acerque alguien (dudas, explicar la carta…) */
    WAITER,
    /** Pedir la cuenta */
    BILL
}
