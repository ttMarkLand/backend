package com.example.demo.domain.order.controller;

import com.example.demo.domain.order.dto.MyPaymentListRes;
import com.example.demo.domain.order.dto.MyPaymentQuery;
import com.example.demo.domain.order.service.MyPageOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/my-page")
public class MyPageOrdersController {
    private final MyPageOrderService myPageOrderService;

    @GetMapping("/orderList")
    public ResponseEntity<MyPaymentListRes> getMyPageOrders(
            @RequestParam("userId") Long userId,
            @RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
            @RequestParam(value = "q", required = false, defaultValue = "") String q,
            @RequestParam(value = "period", required = false, defaultValue = "3M") String period,
            @RequestParam(value = "sort", required = false, defaultValue = "LATEST") String sort,
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size) {

        // 프론트의 1-base 페이지를 Spring Data JPA의 0-base로 변환
        var pageable = PageRequest.of(
                Math.max(0, page - 1),
                Math.min(Math.max(size, 1), 50));

        var query = new MyPaymentQuery(status, q, period, sort);
        var result = myPageOrderService.getMyPageOrders(userId, query, pageable);

        return ResponseEntity.ok(result);
    }

}
