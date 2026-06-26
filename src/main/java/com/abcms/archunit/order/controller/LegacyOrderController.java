package com.abcms.archunit.order.controller;

import org.springframework.stereotype.Service;

// controller 패키지에 @Service
@Service
public class LegacyOrderController {

    public String legacyEndpoint() {
        return "legacy-order";
    }
}
