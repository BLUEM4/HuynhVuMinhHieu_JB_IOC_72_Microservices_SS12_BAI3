package com.shop.flashsale.service;

import com.shop.flashsale.model.Product;
import com.shop.flashsale.repository.ProductRepository;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

@Service
public class FlashSaleService {

    private static final Logger log = LoggerFactory.getLogger(FlashSaleService.class);

    private final ProductRepository productRepository;
    private final RedissonClient redissonClient;

    public FlashSaleService(ProductRepository productRepository, RedissonClient redissonClient) {
        this.productRepository = productRepository;
        this.redissonClient = redissonClient;
    }

   
    public String buyProduct(Long productId) {
        String lockKey = "lock:product:" + productId;
        RLock lock = redissonClient.getLock(lockKey);

        boolean acquired = false;
        try {
          
            acquired = lock.tryLock(5, 10, TimeUnit.SECONDS);

            if (!acquired) {
                log.warn(">>> Khong gianh duoc khoa {} - he thong dang qua tai", lockKey);
                return "He thong dang xu ly qua nhieu yeu cau, vui long thu lai sau";
            }

            log.info(">>> Thread {} DA GIANH duoc khoa {}", Thread.currentThread().getName(), lockKey);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new NoSuchElementException("Khong tim thay san pham id=" + productId));

            if (product.getStock() <= 0) {
                log.info(">>> San pham id={} DA HET HANG, tu choi ban", productId);
                return "San pham da het hang";
            }

            product.setStock(product.getStock() - 1);
            productRepository.save(product);
            log.info(">>> Ban thanh cong san pham id={}, con lai {} don vi", productId, product.getStock());

            return "Mua hang thanh cong! San pham con lai: " + product.getStock();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "He thong bi gian doan, vui long thu lai";
        } finally {
            
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info(">>> Thread {} DA GIAI PHONG khoa {}", Thread.currentThread().getName(), lockKey);
            }
        }
    }
}
