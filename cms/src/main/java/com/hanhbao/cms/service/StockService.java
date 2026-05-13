package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.StockImportRequest;
import com.hanhbao.cms.entity.ProductVariant;
import com.hanhbao.cms.entity.Stock;
import com.hanhbao.cms.entity.StockMovement;
import com.hanhbao.cms.entity.StockMovementType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hanhbao.cms.repository.ProductVariantRepository;
import com.hanhbao.cms.repository.StockMovementRepository;
import com.hanhbao.cms.repository.StockRepository;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository movementRepository;
    private final ProductVariantRepository variantRepository;

    @Transactional
    public void importStock(StockImportRequest req, Integer operatorId) {
        ProductVariant variant = variantRepository.findById(req.getVariantId())
                .orElseThrow(() -> AppException.notFound("Variant not found"));

        Stock stock = stockRepository.findByVariantVariantId(req.getVariantId())
                .orElseGet(() -> Stock.builder().variant(variant).build());

        stock.setAvailableQuantity(stock.getAvailableQuantity() + req.getQuantity());
        stockRepository.save(stock);

        // Ghi log movement
        movementRepository.save(StockMovement.builder()
                .variant(variant)
                .changeAmount(req.getQuantity())
                .type(StockMovementType.IMPORT)
                .note(req.getNote() != null ? req.getNote() : "Manual import by operator " + operatorId)
                .build());
    }

    @Transactional
    public void adjustStock(Integer variantId, Integer newQuantity, String note, Integer operatorId) {
        Stock stock = stockRepository.findByVariantVariantId(variantId)
                .orElseThrow(() -> AppException.notFound("Stock not found for variant: " + variantId));

        int diff = newQuantity - stock.getAvailableQuantity();
        stock.setAvailableQuantity(newQuantity);
        stockRepository.save(stock);

        movementRepository.save(StockMovement.builder()
                .variant(stock.getVariant())
                .changeAmount(diff)
                .type(StockMovementType.ADJUST)
                .note(note != null ? note : "Adjustment by operator " + operatorId)
                .build());
    }
}