package com.cake.delivery.config;

import com.cake.delivery.entity.*;
import com.cake.delivery.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ProductRepository productRepository,
                           BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Создаём пользователей, если их нет
        if (userRepository.count() == 0) {
            // Клиент
            User client = new User(
                    "Иван Клиентов",
                    "+79991234567",
                    "client@test.com",
                    passwordEncoder.encode("password"),
                    "CLIENT"
            );
            userRepository.save(client);

            // Кондитер
            User confectioner = new User(
                    "Мария Кондитерова",
                    "+79992345678",
                    "confectioner@test.com",
                    passwordEncoder.encode("password"),
                    "CONFECTIONER"
            );
            userRepository.save(confectioner);

            // Курьер
            User courier = new User(
                    "Петр Курьеров",
                    "+79993456789",
                    "courier@test.com",
                    passwordEncoder.encode("password"),
                    "COURIER"
            );
            userRepository.save(courier);

            // Владелец
            User owner = new User(
                    "Анна Владельцева",
                    "+79994567890",
                    "owner@test.com",
                    passwordEncoder.encode("password"),
                    "OWNER"
            );
            userRepository.save(owner);

            System.out.println("✅ Создано 4 пользователя:");
            System.out.println("   Клиент: client@test.com / password");
            System.out.println("   Кондитер: confectioner@test.com / password");
            System.out.println("   Курьер: courier@test.com / password");
            System.out.println("   Владелец: owner@test.com / password");
        }

        // Создаём торты, если их нет
        if (productRepository.count() == 0) {
            Product cake1 = new Product(
                    "Наполеон",
                    "Классический слоеный торт с заварным кремом",
                    2500.0,
                    "Классические"
            );
            cake1.setWeight(1.5);
            cake1.setComposition("Мука, яйца, сахар, масло, заварной крем");
            productRepository.save(cake1);

            Product cake2 = new Product(
                    "Медовик",
                    "Нежный медовый торт со сметанным кремом",
                    2200.0,
                    "Классические"
            );
            cake2.setWeight(2.0);
            cake2.setComposition("Мед, мука, яйца, сахар, сметана");
            productRepository.save(cake2);

            Product cake3 = new Product(
                    "Прага",
                    "Шоколадный бисквит с шоколадным кремом",
                    2800.0,
                    "Шоколадные"
            );
            cake3.setWeight(1.8);
            cake3.setComposition("Какао, шоколад, бисквит, масло");
            productRepository.save(cake3);

            Product cake4 = new Product(
                    "Чизкейк",
                    "Нежный творожный чизкейк с ягодным топпингом",
                    3000.0,
                    "Современные"
            );
            cake4.setWeight(1.2);
            cake4.setComposition("Творог, печенье, ягоды, сливки");
            productRepository.save(cake4);

            Product cake5 = new Product(
                    "Тирамису",
                    "Итальянский десерт с маскарпоне и кофе",
                    3200.0,
                    "Современные"
            );
            cake5.setWeight(1.5);
            cake5.setComposition("Кофе, маскарпоне, бисквит, какао");
            productRepository.save(cake5);

            System.out.println("✅ Создано 5 тортов");
        }
    }
}