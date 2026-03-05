package com.example.shipping.shipping;

import com.example.shipping.shipping.CombinedShippingResponseDTO;
import com.example.shipping.common.dto.NearestWarehouseResponseDTO;
import com.example.shipping.shipping.ShippingRequestDTO;
import com.example.shipping.common.dto.WarehouseLocationDTO;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.common.exception.CustomerNotFoundException;
import com.example.shipping.common.exception.GlobalExceptionHandler;
import com.example.shipping.shipping.ShippingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

@WebMvcTest(controllers = ShippingController.class)
class ShippingControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private ShippingService shippingService;

        @Test
        void calculateShippingCharge_ValidRequest_ShouldReturn200OK() throws Exception {
                // Arrange
                ShippingRequestDTO request = new ShippingRequestDTO(1L, 2L, DeliverySpeed.STANDARD);

                WarehouseLocationDTO locationDTO = WarehouseLocationDTO.builder()
                                .lat(100.0)
                                .longitude(200.0)
                                .build();
                NearestWarehouseResponseDTO nearest = NearestWarehouseResponseDTO.builder()
                                .warehouseId(5L)
                                .warehouseLocation(locationDTO)
                                .build();
                CombinedShippingResponseDTO responseDTO = CombinedShippingResponseDTO.builder()
                                .shippingCharge(new BigDecimal("1781.80"))
                                .nearestWarehouse(nearest)
                                .build();

                when(shippingService.calculateShipping(eq(1L), eq(2L), eq(DeliverySpeed.STANDARD)))
                                .thenReturn(responseDTO);

                // Act
                ResultActions result = mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)));

                // Assert
                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$.shippingCharge").value(1781.80))
                                .andExpect(jsonPath("$.nearestWarehouse.warehouseId").value(5))
                                .andExpect(jsonPath("$.nearestWarehouse.warehouseLocation.lat").value(100.0))
                                .andExpect(jsonPath("$.nearestWarehouse.warehouseLocation.long").value(200.0));
        }

        @Test
        void calculateShippingCharge_InvalidRequest_ShouldReturn400BadRequest() throws Exception {
                // Arrange
                // SellerId is null (violates @NotNull)
                ShippingRequestDTO request = new ShippingRequestDTO(null, 2L, DeliverySpeed.STANDARD);

                // Act
                ResultActions result = mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)));

                // Assert
                result.andExpect(status().isBadRequest());
        }

        @Test
        void calculateShippingCharge_ServiceThrowsException_ShouldReturnStructuredError() throws Exception {
                // Arrange
                ShippingRequestDTO request = new ShippingRequestDTO(1L, 99L, DeliverySpeed.STANDARD);

                when(shippingService.calculateShipping(eq(1L), eq(99L), eq(DeliverySpeed.STANDARD)))
                                .thenThrow(new CustomerNotFoundException("Customer not found with ID: 99"));

                // Act
                ResultActions result = mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)));

                // Assert
                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.timestamp").exists())
                                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"))
                                .andExpect(jsonPath("$.message").value("Customer not found with ID: 99"));
        }
}
