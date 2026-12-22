package com.nexora.product.service.impl;

import com.nexora.product.dto.StockReservationRequest;
import com.nexora.product.dto.StockReservationResponse;
import com.nexora.product.entity.Product;
import com.nexora.product.entity.StockReservation;
import com.nexora.product.entity.ReservationStatus;
import com.nexora.product.repository.ProductRepository;
import com.nexora.product.repository.StockReservationRepository;
import com.nexora.product.service.InventoryService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;

    private final StockReservationRepository reservationRepository;

    public InventoryServiceImpl(
            ProductRepository productRepository,
            StockReservationRepository reservationRepository) {

        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional
    public StockReservationResponse reserve(
            StockReservationRequest request) {

        validateIds(request.orderId(), request.productId());

        if (request.quantity() == null || request.quantity() <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Quantity must be positive"
            );
        }

        Product product = lockProduct(request.productId());

        var existing = reservationRepository.findForUpdate(
            request.orderId(),
            request.productId()
        );

        if (existing.isPresent()) {

            StockReservation reservation = existing.get();

            if (reservation.getStatus() == ReservationStatus.RELEASED) {
                throw conflict("Reservation already released");
            }

            if (!reservation.getQuantity().equals(request.quantity())) {
                throw conflict("Reservation quantity mismatch");
            }

            return toResponse(reservation);
        }

        if (product.getStock() < request.quantity()) {
            throw conflict("Insufficient product stock");
        }

        product.setStock(
            product.getStock() - request.quantity()
        );

        productRepository.save(product);

        StockReservation reservation = new StockReservation(
            request.orderId(),
            request.productId(),
            request.quantity()
        );

        return toResponse(
            reservationRepository.saveAndFlush(reservation)
        );
    }

    @Override
    @Transactional
    public StockReservationResponse confirm(
            Long orderId,
            Long productId) {

        validateIds(orderId, productId);

        lockProduct(productId);

        StockReservation reservation =
            findReservation(orderId, productId);

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return toResponse(reservation);
        }

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            throw conflict("Released reservation cannot be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);

        return toResponse(
            reservationRepository.saveAndFlush(reservation)
        );
    }

    @Override
    @Transactional
    public StockReservationResponse release(
            Long orderId,
            Long productId) {

        validateIds(orderId, productId);

        Product product = lockProduct(productId);

        var existing = reservationRepository.findForUpdate(
            orderId,
            productId
        );

        if (existing.isEmpty()) {

            StockReservation marker = new StockReservation(
                orderId,
                productId,
                0
            );

            marker.setStatus(ReservationStatus.RELEASED);

            return toResponse(
                reservationRepository.saveAndFlush(marker)
            );
        }

        StockReservation reservation = existing.get();

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return toResponse(reservation);
        }

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            throw conflict("Confirmed reservation cannot be released");
        }

        long restoredStock =
            (long) product.getStock() + reservation.getQuantity();

        if (restoredStock > Integer.MAX_VALUE) {
            throw conflict("Stock limit exceeded");
        }

        product.setStock((int) restoredStock);

        reservation.setStatus(ReservationStatus.RELEASED);

        productRepository.save(product);

        return toResponse(
            reservationRepository.saveAndFlush(reservation)
        );
    }

    private void validateIds(Long orderId, Long productId) {

        if (orderId == null || orderId <= 0 ||
                productId == null || productId <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Order ID and Product ID must be positive"
            );
        }
    }

    private Product lockProduct(Long productId) {

        return productRepository.findByIdForUpdate(productId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"
            ));
    }

    private StockReservation findReservation(
            Long orderId,
            Long productId) {

        return reservationRepository.findForUpdate(orderId, productId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Reservation not found"
            ));
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
            HttpStatus.CONFLICT,
            message
        );
    }

    private StockReservationResponse toResponse(
            StockReservation reservation) {

        return new StockReservationResponse(
            reservation.getId(),
            reservation.getOrderId(),
            reservation.getProductId(),
            reservation.getQuantity(),
            reservation.getStatus()
        );
    }
}
