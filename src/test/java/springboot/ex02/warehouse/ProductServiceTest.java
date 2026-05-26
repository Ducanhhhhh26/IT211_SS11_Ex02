package springboot.ex02.warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import springboot.ex02.service.ProductService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("1. Thêm số lượng hợp lệ vào sản phẩm hiện có (Happy Path)")
    void updateStock_IncreaseValidQuantity_ShouldSuccess() {
        // Arrange
        String productId = "PROD-001";
        ProductService.Product mockProduct = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(ProductService.Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        int updatedStock = productService.updateStock(productId, 5);

        // Assert
        assertThat(updatedStock).isEqualTo(15);
        assertThat(mockProduct.getStockQuantity()).isEqualTo(15);
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("2. Trừ số lượng hợp lệ từ sản phẩm hiện có (Happy Path)")
    void updateStock_DecreaseValidQuantity_ShouldSuccess() {
        // Arrange
        String productId = "PROD-001";
        ProductService.Product mockProduct = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(ProductService.Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        int updatedStock = productService.updateStock(productId, -4);

        // Assert
        assertThat(updatedStock).isEqualTo(6);
        assertThat(mockProduct.getStockQuantity()).isEqualTo(6);
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("3. Cố gắng trừ số lượng lớn hơn tồn kho hiện có (Unhappy Path)")
    void updateStock_ResultingNegativeStock_ShouldThrowException() {
        // Arrange
        String productId = "PROD-001";
        ProductService.Product mockProduct = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(mockProduct));

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock(productId, -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Resulting stock would be negative");

        // Đảm bảo không lưu dữ liệu sai vào DB
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("4. Cập nhật tồn kho cho sản phẩm không tồn tại (Unhappy Path)")
    void updateStock_ProductNotFound_ShouldThrowException() {
        // Arrange
        String productId = "INVALID-ID";
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock(productId, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found with ID: " + productId);

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("5. Kiểm tra phương thức save được gọi đúng cách với data chính xác")
    void updateStock_ShouldCallSaveWithCorrectData() {
        // Arrange
        String productId = "PROD-002";
        ProductService.Product mockProduct = new ProductService.Product(productId, 20);
        when(productRepository.findById(productId)).thenReturn(Optional.of(mockProduct));

        // Act
        productService.updateStock(productId, 10);

        // Assert sử dụng ArgumentCaptor để kiểm tra object truyền vào repo
        ArgumentCaptor<ProductService.Product> productCaptor = ArgumentCaptor.forClass(ProductService.Product.class);
        verify(productRepository, times(1)).save(productCaptor.capture());

        ProductService.Product savedProduct = productCaptor.getValue();
        assertThat(savedProduct.getId()).isEqualTo(productId);
        assertThat(savedProduct.getStockQuantity()).isEqualTo(30);
    }
}