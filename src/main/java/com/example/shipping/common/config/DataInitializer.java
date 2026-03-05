package com.example.shipping.common.config;

import com.example.shipping.common.entity.Customer;
import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.repository.CustomerRepository;
import com.example.shipping.common.repository.ProductRepository;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.common.repository.WarehouseRepository;
import com.example.shipping.order.Order;
import com.example.shipping.order.OrderItem;
import com.example.shipping.order.OrderRepository;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

        private final SellerRepository sellerRepository;
        private final CustomerRepository customerRepository;
        private final WarehouseRepository warehouseRepository;
        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;

        @Override
        public void run(String... args) {
                log.info("Initializing sample data...");

                // 1. Sellers (10 Sellers)
                Seller s1 = Seller.builder().id(1L).name("Rajesh Rao (Hyderabad - Kondapur)").latitude(17.4622)
                                .longitude(78.3568).build();
                Seller s2 = Seller.builder().id(2L).name("Priya Patel (Ahmedabad)").latitude(23.0225).longitude(72.5714)
                                .build();
                Seller s3 = Seller.builder().id(3L).name("Lakshmi Devi (Hyderabad - Kukatpally)").latitude(17.4833)
                                .longitude(78.4011).build();
                Seller s4 = Seller.builder().id(4L).name("Amit Sharma (Mumbai - Andheri)").latitude(19.1136)
                                .longitude(72.8697).build();
                Seller s5 = Seller.builder().id(5L).name("Karthik N (Bengaluru - Koramangala)").latitude(12.9352)
                                .longitude(77.6245).build();
                Seller s6 = Seller.builder().id(6L).name("Sunita Das (Kolkata - Salt Lake)").latitude(22.5868)
                                .longitude(88.4178).build();
                Seller s7 = Seller.builder().id(7L).name("Vivek Reddy (Hyderabad - Jubilee Hills)").latitude(17.4299)
                                .longitude(78.4121).build();
                Seller s8 = Seller.builder().id(8L).name("Anjali Gupta (Delhi - Rohini)").latitude(28.7041)
                                .longitude(77.1025).build();
                Seller s9 = Seller.builder().id(9L).name("Suresh Kumar (Chennai - Adyar)").latitude(13.0012)
                                .longitude(80.2565).build();
                Seller s10 = Seller.builder().id(10L).name("Meena Krish (Pune - Hinjewadi)").latitude(18.5913)
                                .longitude(73.7389).build();
                Seller s11 = Seller.builder().id(11L).name("Abhinav P (Charminar)").latitude(17.3614)
                                .longitude(78.4745).build();
                Seller s12 = Seller.builder().id(12L).name("Manasa V (Madhapur IT)").latitude(17.4483)
                                .longitude(78.3915).build();
                Seller s13 = Seller.builder().id(13L).name("Koteshwar Rao (Somajiguda)").latitude(17.4228)
                                .longitude(78.4585).build();
                Seller s14 = Seller.builder().id(14L).name("Srinivas T (Hitech City)").latitude(17.4435)
                                .longitude(78.3772).build();
                Seller s15 = Seller.builder().id(15L).name("Balu K (Secunderabad East)").latitude(17.4403)
                                .longitude(78.4989).build();
                sellerRepository.saveAll(
                                List.<Seller>of(s1, s2, s3, s4, s5, s6, s7, s8, s9, s10, s11, s12, s13, s14, s15));

                // 2. Customers (10 Customers)
                Customer c1 = Customer.builder().name("Vikram Singh (Hyderabad - Gachibowli)").phoneNumber("9848012341")
                                .latitude(17.4401).longitude(78.3489).build();
                Customer c2 = Customer.builder().name("Sneha Reddy (Hyderabad - Banjara Hills)")
                                .phoneNumber("9848012342")
                                .latitude(17.4126).longitude(78.4483).build();
                Customer c3 = Customer.builder().name("Anitha Goud (Secunderabad)").phoneNumber("9848012343")
                                .latitude(17.4399).longitude(78.4983).build();
                Customer c4 = Customer.builder().name("Arjun Varma (Hyderabad - Miyapur)").phoneNumber("9848012344")
                                .latitude(17.4948).longitude(78.3500).build();
                Customer c5 = Customer.builder().name("Deepa J (Hyderabad - Ameerpet)").phoneNumber("9848012345")
                                .latitude(17.4375).longitude(78.4482).build();
                Customer c6 = Customer.builder().name("Rahul M (Bengaluru - Indiranagar)").phoneNumber("9848012346")
                                .latitude(12.9784).longitude(77.6408).build();
                Customer c7 = Customer.builder().name("Pooja K (Mumbai - Powai)").phoneNumber("9848012347")
                                .latitude(19.1176).longitude(72.9060).build();
                Customer c8 = Customer.builder().name("Sanjay T (Delhi - Dwarka)").phoneNumber("9848012348")
                                .latitude(28.5823).longitude(77.0500).build();
                Customer c9 = Customer.builder().name("Ritu S (Pune - Viman Nagar)").phoneNumber("9848012349")
                                .latitude(18.5679).longitude(73.9143).build();
                Customer c10 = Customer.builder().name("Mahesh B (Hyderabad - Begumpet)").phoneNumber("9848012350")
                                .latitude(17.4447).longitude(78.4664).build();
                Customer c11 = Customer.builder().name("Pranati L (Madhapur)").phoneNumber("9848012351")
                                .latitude(17.4406).longitude(78.3911).build();
                Customer c12 = Customer.builder().name("Zeeshan A (Tolichowki)").phoneNumber("9848012352")
                                .latitude(17.3970).longitude(78.4124).build();
                Customer c13 = Customer.builder().name("Gayatri P (Secunderabad)").phoneNumber("9848012353")
                                .latitude(17.4500).longitude(78.5000).build();
                Customer c14 = Customer.builder().name("Vamshi K (Uppal)").phoneNumber("9848012354")
                                .latitude(17.3984).longitude(78.5583).build();
                Customer c15 = Customer.builder().name("Shiva G (Begumpet)").phoneNumber("9848012355")
                                .latitude(17.4518).longitude(78.4672).build();
                customerRepository.saveAll(
                                List.<Customer>of(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10, c11, c12, c13, c14, c15));

                // 3. Warehouses (6 Centers)
                Warehouse wh1 = Warehouse.builder().id(1L).name("North Hub (Gurgaon)").latitude(28.4595)
                                .longitude(77.0266).build();
                Warehouse wh2 = Warehouse.builder().id(2L).name("West Hub (Pune)").latitude(18.5204).longitude(73.8567)
                                .build();
                Warehouse wh3 = Warehouse.builder().id(3L).name("South Hub (Bengaluru)").latitude(12.9716)
                                .longitude(77.5946).build();
                Warehouse wh4 = Warehouse.builder().id(4L).name("Central Hub (Hyderabad - Uppal)").latitude(17.4022)
                                .longitude(78.5611).build();
                Warehouse wh5 = Warehouse.builder().id(5L).name("East Hub (Kolkata)").latitude(22.5726)
                                .longitude(88.3639)
                                .build();
                Warehouse wh6 = Warehouse.builder().id(6L).name("Coastal Hub (Chennai)").latitude(13.0827)
                                .longitude(80.2707).build();
                Warehouse wh7 = Warehouse.builder().id(7L).name("Local Hub (Hitech City)").latitude(17.4474)
                                .longitude(78.3762).build();
                Warehouse wh8 = Warehouse.builder().id(8L).name("Old City Hub (Charminar)").latitude(17.3616)
                                .longitude(78.4746).build();
                Warehouse wh9 = Warehouse.builder().id(9L).name("North Hub (Secunderabad)").latitude(17.4401)
                                .longitude(78.4988).build();
                Warehouse wh10 = Warehouse.builder().id(10L).name("Metropolis Hub (Begumpet)").latitude(17.4448)
                                .longitude(78.4665).build();
                Warehouse wh11 = Warehouse.builder().id(11L).name("East Hub (L.B. Nagar)").latitude(17.3457)
                                .longitude(78.5522).build();
                warehouseRepository
                                .saveAll(List.<Warehouse>of(wh1, wh2, wh3, wh4, wh5, wh6, wh7, wh8, wh9, wh10, wh11));

                // 4. Products (10 Products)
                Product p1 = Product.builder().name("Wireless Mouse").price(BigDecimal.valueOf(1500))
                                .weightInKg(0.15).lengthCm(12).widthCm(7).heightCm(4).seller(s1).build();
                Product p2 = Product.builder().name("Ergonomic Chair").price(BigDecimal.valueOf(12500))
                                .weightInKg(12.0).lengthCm(60).widthCm(60).heightCm(110).seller(s3).build();
                Product p3 = Product.builder().name("Mechanical Keyboard").price(BigDecimal.valueOf(4500))
                                .weightInKg(1.2).lengthCm(45).widthCm(15).heightCm(4).seller(s1).build();
                Product p4 = Product.builder().name("Laptop Backpack").price(BigDecimal.valueOf(2500))
                                .weightInKg(0.8).lengthCm(48).widthCm(32).heightCm(15).seller(s3).build();
                Product p5 = Product.builder().name("27-inch Monitor").price(BigDecimal.valueOf(18500))
                                .weightInKg(5.5).lengthCm(65).widthCm(40).heightCm(15).seller(s5).build();
                Product p6 = Product.builder().name("Smart LED Bulb").price(BigDecimal.valueOf(800))
                                .weightInKg(0.1).lengthCm(10).widthCm(6).heightCm(6).seller(s8).build();
                Product p7 = Product.builder().name("Coffee Grinder").price(BigDecimal.valueOf(3200))
                                .weightInKg(1.5).lengthCm(25).widthCm(15).heightCm(15).seller(s2).build();
                Product p8 = Product.builder().name("Noise Cancelling Headphones").price(BigDecimal.valueOf(14000))
                                .weightInKg(0.3).lengthCm(20).widthCm(18).heightCm(8).seller(s4).build();
                Product p9 = Product.builder().name("Standing Desk Converter").price(BigDecimal.valueOf(9500))
                                .weightInKg(10.0).lengthCm(80).widthCm(50).heightCm(10).seller(s6).build();
                Product p10 = Product.builder().name("USB-C Hub").price(BigDecimal.valueOf(2200))
                                .weightInKg(0.1).lengthCm(10).widthCm(3).heightCm(1).seller(s1).build();
                Product p11 = Product.builder().name("Gaming Mouse Pad").price(BigDecimal.valueOf(1200))
                                .weightInKg(0.2).lengthCm(40).widthCm(40).heightCm(0.5).seller(s9).build();
                Product p12 = Product.builder().name("Webcam 1080p").price(BigDecimal.valueOf(5500))
                                .weightInKg(0.25).lengthCm(10).widthCm(5).heightCm(5).seller(s10).build();
                Product p13 = Product.builder().name("Desktop Lamp").price(BigDecimal.valueOf(1800))
                                .weightInKg(1.2).lengthCm(15).widthCm(15).heightCm(40).seller(s8).build();
                Product p14 = Product.builder().name("Smart Water Bottle").price(BigDecimal.valueOf(2500))
                                .weightInKg(0.5).lengthCm(25).widthCm(8).heightCm(8).seller(s7).build();
                Product p15 = Product.builder().name("Premium Pearls Set").price(BigDecimal.valueOf(25000))
                                .weightInKg(0.2).lengthCm(15).widthCm(15).heightCm(5).seller(s11).build();
                Product p16 = Product.builder().name("Shahi Biryani Masala Pack").price(BigDecimal.valueOf(1500))
                                .weightInKg(1.0).lengthCm(20).widthCm(10).heightCm(5).seller(s12).build();
                Product p17 = Product.builder().name("Bidri Art Flower Vase").price(BigDecimal.valueOf(8500))
                                .weightInKg(2.5).lengthCm(30).widthCm(15).heightCm(15).seller(s13).build();
                Product p18 = Product.builder().name("Lacquer Bangles (Set)").price(BigDecimal.valueOf(3500))
                                .weightInKg(0.4).lengthCm(10).widthCm(10).heightCm(8).seller(s14).build();
                Product p19 = Product.builder().name("Pochampally Ikkat Saree").price(BigDecimal.valueOf(12000))
                                .weightInKg(0.8).lengthCm(40).widthCm(30).heightCm(5).seller(s15).build();

                productRepository
                                .saveAll(List.<Product>of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14,
                                                p15, p16, p17, p18, p19));

                // 5. Orders (15 Orders with Items)
                for (int i = 1; i <= 15; i++) {
                        Order order = Order.builder()
                                        .seller(i <= 3 ? s1 : (i <= 6 ? s11 : (i <= 9 ? s12 : s5)))
                                        .customer(i % 5 == 0 ? c11 : (i % 3 == 0 ? c12 : c13))
                                        .deliverySpeed(i % 2 == 0 ? DeliverySpeed.EXPRESS : DeliverySpeed.STANDARD)
                                        .finalShippingCharge(BigDecimal.valueOf(100 + (i * 20)))
                                        .build();

                        OrderItem item1 = OrderItem.builder().order(order).product(i <= 10 ? p1 : p15).quantity(1)
                                        .build();
                        OrderItem item2 = OrderItem.builder().order(order).product(i <= 10 ? p3 : p16).quantity(2)
                                        .build();
                        order.setItems(new java.util.ArrayList<>(List.of(item1, item2)));
                        orderRepository.save(order);
                }

                log.info("Expansion Complete - Added 5 additional records for Hyderabad locations.");
        }
}
