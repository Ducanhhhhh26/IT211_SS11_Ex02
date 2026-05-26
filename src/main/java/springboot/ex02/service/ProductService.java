package springboot.ex02.service;

import java.util.Optional;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Cập nhật số lượng tồn kho của sản phẩm.
     * * @param productId      ID của sản phẩm cần cập nhật
     * @param quantityChange Số lượng thay đổi (dương là nhập hàng, âm là xuất hàng/bán hàng)
     * @return Số lượng tồn kho mới sau khi cập nhật
     * @throws IllegalArgumentException Nếu sản phẩm không tồn tại hoặc tồn kho sau cập nhật < 0
     */
    public int updateStock(String productId, int quantityChange) {
        // 1. Kiểm tra sản phẩm có tồn tại hay không
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }

        Product product = productOpt.get();
        int currentStock = product.getStockQuantity();
        int newStock = currentStock + quantityChange;

        // 2. Quy tắc nghiệp vụ: Không cho phép tồn kho âm
        if (newStock < 0) {
            throw new IllegalArgumentException("Action rejected: Resulting stock would be negative. Current stock: " + currentStock);
        }

        // 3. Cập nhật trạng thái object
        product.setStockQuantity(newStock);

        // 4. Sửa lỗi: Ghi nhận thay đổi vào Cơ sở dữ liệu
        productRepository.save(product);

        return newStock;
    }

    // Giả định các class/interface giữ nguyên cấu trúc cấu hình:
    public static class Product {
        private String id;
        private int stockQuantity;

        public Product(String id, int stockQuantity) {
            this.id = id;
            this.stockQuantity = stockQuantity;
        }

        public String getId() { return id; }
        public int getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    }

    public interface ProductRepository {
        Optional<Product> findById(String id);
        Product save(Product product);
    }
}