package com.ey.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ey.dto.OrderCreateRequest;
import com.ey.dto.OrderItemRequest;
import com.ey.dto.OrderItemResponse;
import com.ey.dto.OrderResponse;
import com.ey.entity.Address;
import com.ey.entity.Order;
import com.ey.entity.OrderItem;
import com.ey.entity.Product;
import com.ey.entity.User;
import com.ey.repository.AddressRepository;
import com.ey.repository.OrderItemRepository;
import com.ey.repository.OrderRepository;
import com.ey.repository.ProductRepository;
import com.ey.repository.UserRepository;
import com.ey.security.AuthUtil;

@Service
public class OrderServiceImpl implements OrderService {


	@Autowired
    private OrderRepository orderRepository;
	
	@Autowired
    private OrderItemRepository orderItemRepository;
	
	@Autowired
    private ProductRepository productRepository;
	
	@Autowired
    private UserRepository userRepository;
	
	@Autowired
    private AddressRepository addressRepository;


	@Override
    public OrderResponse placeOrder(OrderCreateRequest orderRequest) {
    	Long userId = AuthUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = addressRepository.findByUserId(userId);
        if (address == null) {
        	new RuntimeException("Address not found");        
        }

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setStatus("PENDING");
        order.setPlacedAt(LocalDateTime.now());

        order = orderRepository.save(order);

        double total = 0.0;

        for (OrderItemRequest itemRequest : orderRequest.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));

            if (product.getQuantity() < itemRequest.getQty()) {
                throw new RuntimeException("Insufficient quantity for product: " + product.getTitle());
            }

            product.setQuantity(product.getQuantity() - itemRequest.getQty());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQty(itemRequest.getQty());
            orderItem.setUnitPrice(product.getPrice());  

            orderItemRepository.save(orderItem);

            total += product.getPrice() * itemRequest.getQty();
        }

        order.setTotal(total);
        orderRepository.save(order);

        return toResponse(order);
    }
	
	@Override
	public List<OrderResponse> getAllOrders(){
		List<Order> orders = orderRepository.findAll();
		return orders.stream().map(this::toResponse).collect(Collectors.toList());
	}

    @Override
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return toResponse(order);
    }

    @Override
    public List<OrderResponse> getOrdersByUserId() {
    	Long userId = AuthUtil.getCurrentUserId();
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setAddressId(order.getAddress().getId());
        response.setStatus(order.getStatus());
        response.setPlacedAt(order.getPlacedAt());
        response.setTotal(order.getTotal());

        List<OrderItemResponse> items = order.getOrderItems().stream().map(item -> {
            OrderItemResponse itemResponse = new OrderItemResponse();
            itemResponse.setProductId(item.getProduct().getId());
            itemResponse.setProductTitle(item.getProduct().getTitle());
            itemResponse.setQty(item.getQty());
            itemResponse.setUnitPrice(item.getUnitPrice());
            return itemResponse;
        }).collect(Collectors.toList());

        response.setItems(items);

        return response;
    }
}
