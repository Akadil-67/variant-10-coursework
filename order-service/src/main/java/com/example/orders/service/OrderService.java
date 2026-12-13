package com.example.orders.service;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Тапсырыстың өмірлік циклін басқарады және төлем шешімін ішкі күйге аударады.
 */
@Service
public class OrderService {

    public static final int UNIT_PRICE = 100;

    private final OrderRepository repository;
    private final PaymentGateway paymentGateway;

    /**
     * Тапсырыс сақтау орнын және төлем портын енгізеді.
     *
     * @param repository тапсырыстардың сақтау орны
     * @param paymentGateway сыртқы төлемнің ішкі порты
     */
    public OrderService(OrderRepository repository, PaymentGateway paymentGateway) {
        this.repository = repository;
        this.paymentGateway = paymentGateway;
    }

    /**
     * Жаңа тапсырысты NEW күйімен тіркейді.
     *
     * @param firstName тапсырыс берушінің аты
     * @param lastName тапсырыс берушінің тегі; v1 үшін бос болуы мүмкін
     * @param item тауар атауы
     * @param quantity тауар саны
     * @return идентификаторы мен тіркелген уақыты бар тапсырыс
     */
    public Order create(String firstName, String lastName, String item, int quantity) {
        Order order = new Order(repository.nextId(), firstName, lastName, item,
                quantity, OrderStatus.NEW, Instant.now());
        return repository.save(order);
    }

    /**
     * Тапсырысты идентификатор бойынша табады.
     *
     * @param id тапсырыс идентификаторы
     * @return сақталған тапсырыс
     * @throws OrderNotFoundException тапсырыс табылмаса
     */
    public Order getById(long id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    /**
     * Тапсырыстарды идентификатор ретімен қайтарады.
     *
     * @param status сүзгі; null болса барлық күй қамтылады
     * @return күй сүзгісіне сәйкес тапсырыстар тізімі
     */
    public List<Order> list(OrderStatus status) {
        return repository.findAll().stream()
                .filter(o -> status == null || o.status() == status)
                .toList();
    }

    /**
     * Берілген күйді сақтайды.
     *
     * @param id тапсырыс идентификаторы
     * @param status сақталатын тапсырыс күйі
     * @return жаңартылған тапсырыс
     * @throws OrderNotFoundException тапсырыс табылмаса
     */
    public Order updateStatus(long id, OrderStatus status) {
        Order order = getById(id);
        return repository.save(order.withStatus(status));
    }

    /**
     * Тапсырысты сақтау орнынан жояды.
     *
     * @param id жойылатын тапсырыстың идентификаторы
     * @throws OrderNotFoundException тапсырыс табылмаса
     */
    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new OrderNotFoundException(id);
        }
    }

    /**
     * Төлем шешімі келгеннен кейін ғана тапсырыс күйін сақтайды.
     *
     * @param id төленетін тапсырыстың идентификаторы
     * @return PAID немесе PAYMENT_FAILED күйіндегі тапсырыс
     * @throws OrderNotFoundException тапсырыс табылмаса
     * @throws OrderAlreadyPaidException тапсырыс бұрын төленсе
     * @throws PaymentServiceUnavailableException төлем ақауы адаптерде өңделсе
     */
    public Order pay(long id) {
        Order order = getById(id);
        if (order.status() == OrderStatus.PAID) {
            throw new OrderAlreadyPaidException(id);
        }
        PaymentResult result = paymentGateway.pay(order.id(), order.quantity() * UNIT_PRICE);
        OrderStatus next = result.approved() ? OrderStatus.PAID : OrderStatus.PAYMENT_FAILED;
        return repository.save(order.withStatus(next));
    }
}
