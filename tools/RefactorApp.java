import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class RefactorApp {

    public static void main(String[] args) throws Exception {
        Map<String, String> moves = new HashMap<>();
        moves.put("Order.java", "com.example.shipping.order");
        moves.put("OrderItem.java", "com.example.shipping.order");
        moves.put("OrderRepository.java", "com.example.shipping.order");

        moves.put("PricingService.java", "com.example.shipping.shipping.pricing");
        moves.put("PricingProperties.java", "com.example.shipping.shipping.pricing");
        moves.put("PricingBreakdown.java", "com.example.shipping.shipping.pricing");
        moves.put("WeightCalculatorService.java", "com.example.shipping.shipping.pricing");
        moves.put("PricingServiceTest.java", "com.example.shipping.shipping.pricing");

        moves.put("DeliveryEstimatorService.java", "com.example.shipping.shipping.delivery");
        moves.put("DeliverySpeed.java", "com.example.shipping.shipping.delivery");

        moves.put("DistanceUtil.java", "com.example.shipping.distance");
        moves.put("DistanceUtilTest.java", "com.example.shipping.distance");

        moves.put("CustomerNotFoundException.java", "com.example.shipping.common.exception");
        moves.put("InvalidWeightException.java", "com.example.shipping.common.exception");
        moves.put("SellerNotFoundException.java", "com.example.shipping.common.exception");
        moves.put("WarehouseNotFoundException.java", "com.example.shipping.common.exception");
        moves.put("GlobalExceptionHandler.java", "com.example.shipping.common.exception");

        moves.put("CacheConfig.java", "com.example.shipping.common.config");
        moves.put("DataInitializer.java", "com.example.shipping.common.config");

        moves.put("ErrorResponseDTO.java", "com.example.shipping.common.dto");
        moves.put("WarehouseLocationDTO.java", "com.example.shipping.common.dto");
        moves.put("NearestWarehouseResponseDTO.java", "com.example.shipping.common.dto");

        moves.put("Customer.java", "com.example.shipping.common.entity");
        moves.put("Seller.java", "com.example.shipping.common.entity");
        moves.put("Product.java", "com.example.shipping.common.entity");
        moves.put("Warehouse.java", "com.example.shipping.common.entity");

        moves.put("CustomerRepository.java", "com.example.shipping.common.repository");
        moves.put("SellerRepository.java", "com.example.shipping.common.repository");
        moves.put("ProductRepository.java", "com.example.shipping.common.repository");
        moves.put("WarehouseRepository.java", "com.example.shipping.common.repository");

        moves.put("WarehouseService.java", "com.example.shipping.common.warehouse");
        moves.put("WarehouseServiceTest.java", "com.example.shipping.common.warehouse");
        moves.put("WarehouseController.java", "com.example.shipping.common.warehouse");

        moves.put("ShippingController.java", "com.example.shipping.shipping");
        moves.put("ShippingService.java", "com.example.shipping.shipping");
        moves.put("ShippingControllerTest.java", "com.example.shipping.shipping");
        moves.put("ShippingServiceTest.java", "com.example.shipping.shipping");
        moves.put("ShippingServiceCachingTest.java", "com.example.shipping.shipping");

        moves.put("TransportStrategy.java", "com.example.shipping.shipping");
        moves.put("AbstractTransportStrategy.java", "com.example.shipping.shipping");
        moves.put("MiniVanStrategy.java", "com.example.shipping.shipping");
        moves.put("MiniVanStrategyTest.java", "com.example.shipping.shipping");
        moves.put("TruckStrategy.java", "com.example.shipping.shipping");
        moves.put("TruckStrategyTest.java", "com.example.shipping.shipping");
        moves.put("AeroplaneStrategy.java", "com.example.shipping.shipping");
        moves.put("AeroplaneStrategyTest.java", "com.example.shipping.shipping");
        moves.put("TransportStrategyFactory.java", "com.example.shipping.shipping");

        moves.put("ShippingRequestDTO.java", "com.example.shipping.shipping");
        moves.put("ShippingResponseDTO.java", "com.example.shipping.shipping");
        moves.put("CombinedShippingResponseDTO.java", "com.example.shipping.shipping");

        Map<String, String> classMapping = new HashMap<>();
        List<Path> javaFiles = new ArrayList<>();

        Files.walk(Paths.get("src")).filter(p -> p.toString().endsWith(".java")).forEach(javaFiles::add);

        System.out.println("Discovered " + javaFiles.size() + " java files.");

        for (Path p : javaFiles) {
            String fileName = p.getFileName().toString();
            String content = Files.readString(p);

            Matcher m = Pattern.compile("package\\s+(.*?);").matcher(content);
            if (!m.find())
                continue;
            String oldPackage = m.group(1);
            String className = fileName.replace(".java", "");
            String oldFQCN = oldPackage + "." + className;

            if (moves.containsKey(fileName)) {
                String newPackage = moves.get(fileName);
                String newFQCN = newPackage + "." + className;
                classMapping.put(oldFQCN, newFQCN);

                String newContent = content.replaceFirst("package\\s+.*?;", "package " + newPackage + ";");

                String currentDirStr = p.getParent().toString();
                String oldDirSuffix = oldPackage.replace(".", File.separator);
                String newDirSuffix = newPackage.replace(".", File.separator);

                String newPathStr;
                int idx = currentDirStr.lastIndexOf(oldDirSuffix);
                if (idx != -1) {
                    newPathStr = currentDirStr.substring(0, idx) + newDirSuffix + File.separator + fileName;
                } else {
                    newPathStr = currentDirStr + File.separator + "temp_" + fileName;
                }

                Path newFilePath = Paths.get(newPathStr);

                Files.createDirectories(newFilePath.getParent());
                Files.writeString(newFilePath, newContent);

                if (!p.normalize().toAbsolutePath().equals(newFilePath.normalize().toAbsolutePath())) {
                    Files.delete(p);
                }
            }
        }

        System.out.println("Pass 1: File moves complete.");

        Files.walk(Paths.get("src"))
                .sorted(Comparator.reverseOrder())
                .filter(Files::isDirectory)
                .forEach(dir -> {
                    try {
                        if (Files.list(dir).count() == 0) {
                            Files.delete(dir);
                        }
                    } catch (Exception ignored) {
                    }
                });

        javaFiles.clear();
        Files.walk(Paths.get("src")).filter(p -> p.toString().endsWith(".java")).forEach(javaFiles::add);

        for (Path p : javaFiles) {
            String content = Files.readString(p);
            String originalContent = content;

            for (Map.Entry<String, String> entry : classMapping.entrySet()) {
                String oldFQCN = entry.getKey();
                String newFQCN = entry.getValue();

                if (!oldFQCN.equals(newFQCN)) {
                    content = content.replace("import " + oldFQCN + ";", "import " + newFQCN + ";");
                }
            }
            if (!content.equals(originalContent)) {
                Files.writeString(p, content);
            }
        }

        System.out.println("Refactoring complete.");
    }
}
