package org.example.it211_session11_bai3;

import org.example.it211_session11_bai3.model.entity.CartItem;
import org.example.it211_session11_bai3.model.entity.Product;
import org.example.it211_session11_bai3.model.entity.ShoppingCart;
import org.example.it211_session11_bai3.repository.CartRepository;
import org.example.it211_session11_bai3.repository.ProductRepository;
import org.example.it211_session11_bai3.service.ShoppingCartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    @Captor
    private ArgumentCaptor<   ShoppingCart> cartCaptor;

    private Product productX;
    private ShoppingCart existingCart;
    private final String USER_ID = "USER_123";
    private final String PRODUCT_ID = "PROD_X";

    @BeforeEach
    void setUp() {
        productX = new Product(PRODUCT_ID, "Product X", 100000.0, 10);
        existingCart = new ShoppingCart(USER_ID, new ArrayList<>());
    }


    @Test
    void addProductToCart_HappyPath() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(productX));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 2);

        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart savedCart = cartCaptor.getValue();

        assertThat(savedCart.getItems()).hasSize(1);
        assertThat(savedCart.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(savedCart.getItems().get(0).getPrice()).isEqualTo(100000.0);
    }

    @Test
    void addProductToCart_CartNotExists_ShouldCreateNewCart() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(productX));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 3);

        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart savedCart = cartCaptor.getValue();

        assertThat(savedCart.getUserId()).isEqualTo(USER_ID);
        assertThat(savedCart.getItems()).hasSize(1);
        assertThat(savedCart.getItems().get(0).getQuantity()).isEqualTo(3);
    }

    @Test
    void addProductToCart_InsufficientStock_ShouldThrowException() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(productX));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        assertThatThrownBy(() -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient stock");

        verify(cartRepository, never()).save(any());
    }

    @Test
    void addProductToCart_ProductNotFound_ShouldThrowException() {
        when(productRepository.findById("INVALID_PROD")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shoppingCartService.addProductToCart(USER_ID, "INVALID_PROD", 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
    }


    @Test
    void updateProductQuantity_HappyPath() {
        existingCart.getItems().add(new CartItem(PRODUCT_ID, 2, 100000.0));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(productX));

        shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 5);

        verify(cartRepository).save(cartCaptor.capture());
        assertThat(cartCaptor.getValue().getItems().get(0).getQuantity()).isEqualTo(5);
    }

    @Test
    void updateProductQuantity_InsufficientStockAfterOthersBought() {
        existingCart.getItems().add(new CartItem(PRODUCT_ID, 5, 100000.0));

        Product reducedStockProduct = new Product(PRODUCT_ID, "Product X", 120000.0, 2);

        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(reducedStockProduct));

        assertThatThrownBy(() -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 7))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient stock");

        verify(cartRepository, never()).save(any());
    }

    @Test
    void updateProductQuantity_NegativeQuantity_ShouldThrowException() {
        assertThatThrownBy(() -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be positive");
    }


    @Test
    void removeProductFromCart_HappyPath() {
        existingCart.getItems().add(new CartItem(PRODUCT_ID, 2, 100000.0));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        verify(cartRepository).save(cartCaptor.capture());
        assertThat(cartCaptor.getValue().getItems()).isEmpty();
    }

    @Test
    void removeProductFromCart_ProductDeletedFromSystem() {
        existingCart.getItems().add(new CartItem(PRODUCT_ID, 2, 100000.0));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        verify(cartRepository).save(cartCaptor.capture());
        assertThat(cartCaptor.getValue().getItems()).isEmpty();
    }

    @Test
    void verifyPriceUpdatesToCurrentPriceWhenModifyingCart() {
        existingCart.getItems().add(new CartItem(PRODUCT_ID, 2, 100000.0));
        Product priceIncreasedProduct = new Product(PRODUCT_ID, "Product X", 150000.0, 10);

        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(priceIncreasedProduct));

        shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 3);

        verify(cartRepository).save(cartCaptor.capture());
        CartItem updatedItem = cartCaptor.getValue().getItems().get(0);

        assertThat(updatedItem.getPrice()).isEqualTo(150000.0);
    }
}