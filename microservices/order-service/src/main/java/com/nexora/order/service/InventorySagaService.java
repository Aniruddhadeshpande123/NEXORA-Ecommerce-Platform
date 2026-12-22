package com.nexora.order.service;

import com.nexora.order.client.ProductServiceClient;
import com.nexora.order.dto.InventoryWorkItem;
import com.nexora.order.entity.InventoryState;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class InventorySagaService {

    private static final Logger log =
        LoggerFactory.getLogger(
            InventorySagaService.class
        );

    private final ProductServiceClient productClient;
    private final OrderPersistenceService persistence;

    public InventorySagaService(
        ProductServiceClient productClient,
        OrderPersistenceService persistence
    ) {

        this.productClient = productClient;
        this.persistence = persistence;
    }

    public void reserveInventory(Long orderId) {

        List<InventoryWorkItem> items =
            persistence.getInventoryWorkItems(orderId);

        for (InventoryWorkItem item : items) {

            if (item.state() == InventoryState.RESERVED) {
                continue;
            }

            if (item.state() == InventoryState.NOT_REQUESTED) {

                persistence.updateInventoryState(
                    orderId,
                    item.productId(),
                    InventoryState.NOT_REQUESTED,
                    InventoryState.RESERVATION_PENDING
                );

            } else if (
                item.state() !=
                    InventoryState.RESERVATION_PENDING
            ) {

                throw new IllegalStateException(
                    "Unexpected inventory state"
                );
            }

            productClient.reserve(
                orderId,
                item.productId(),
                item.quantity()
            );

            persistence.updateInventoryState(
                orderId,
                item.productId(),
                InventoryState.RESERVATION_PENDING,
                InventoryState.RESERVED
            );
        }
    }

    public boolean releaseInventory(Long orderId) {

        boolean completed = true;

        List<InventoryWorkItem> items =
            persistence.getInventoryWorkItems(orderId);

        for (InventoryWorkItem item : items) {

            InventoryState state = item.state();

            if (state == InventoryState.NOT_REQUESTED ||
                state == InventoryState.RELEASED) {

                continue;
            }

            if (state != InventoryState.RESERVED &&
                state != InventoryState.RESERVATION_PENDING &&
                state != InventoryState.RELEASE_PENDING) {

                completed = false;
                continue;
            }

            try {

                if (state != InventoryState.RELEASE_PENDING) {

                    persistence.updateInventoryState(
                        orderId,
                        item.productId(),
                        state,
                        InventoryState.RELEASE_PENDING
                    );
                }

                productClient.release(
                    orderId,
                    item.productId()
                );

                persistence.updateInventoryState(
                    orderId,
                    item.productId(),
                    InventoryState.RELEASE_PENDING,
                    InventoryState.RELEASED
                );

            } catch (RestClientResponseException ex) {

                completed = false;

                log.warn(
                    "Inventory release pending: order={}, product={}, status={}",
                    orderId,
                    item.productId(),
                    ex.getStatusCode().value()
                );

            } catch (RuntimeException ex) {

                completed = false;

                log.warn(
                    "Inventory release requires recovery: order={}, product={}",
                    orderId,
                    item.productId()
                );
            }
        }

        return completed;
    }
}
