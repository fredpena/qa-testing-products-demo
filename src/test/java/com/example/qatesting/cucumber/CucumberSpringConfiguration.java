package com.example.qatesting.cucumber;

import com.example.qatesting.product.ProductController;
import com.example.qatesting.product.ProductService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@CucumberContextConfiguration
@WebMvcTest(ProductController.class)
public class CucumberSpringConfiguration {

    @MockBean
    ProductService productService;
}
