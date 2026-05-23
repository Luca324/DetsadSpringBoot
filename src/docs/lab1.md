Лабораторная работа №7
Тема: Тема: Создание RESTful приложения на Spring Boot.
Цель работы: получение практических навыков при работе с CRUD (Create, Read, Update, Delete) операциями.
Выполнение работы:
Задание 1. Создать RESTful приложения на Spring Boot, которое будет взаимодействовать с базой данных на сервере postgres.
Созданный проект будет иметь следующую структуру
 
Рисунок 1 – Структура проекта
Схема базы данных представлена на рисунке 2.
 
Рисунок 2 – Схема базы данных
1.	Создадим новый проект(тип проекта Spring Boot), Type  - Maven.
 

2.	В следующем окне нам необходимо выбрать нужные для проекта компоненты Spring Framework. Нам будет достаточно Spring Web:
 
3.	Если будет сообщение об ошибке, то добавить JDK
 
После окончания создания проекта IDEA сгенерировала дескриптор развертывания системы сборки Maven — pom.xml и главный класс приложения: Lab5Application. Приведем их код:


4.	Создадим пакет model. Внутри пакета model создадим классы.
(Класс модели, представляющий данные, которые будем хранить в базе данных. Этот класс должен иметь поля, соответствующие столбцам таблицы базы данных)
 
5.	Создадим класс Book

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String author;
    private int yearpublished;

    public Book() {
        // Default constructor
    }

    public Book(String title, String author, int yearPublished) {
        this.title = title;
        this.author = author;
        this.yearpublished = yearPublished;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYearPublished() {
        return yearpublished;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setYearPublished(int yearPublished) {
        this.yearpublished = yearPublished;
    }
}
6.	Добавим spring-boot-starter-data-jpa
 
7.	Также необходимо импортировать классы, рекомендуемые средой разработки
import jakarta.persistence.*;
8.	Создадим класс UserBook
@Entity
@Table(name = "book_users")
public class UserBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;

    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    public UserBook(Long id, String username, Book book) {
        this.id = id;
        this.username = username;
        this.book = book;
    }

    public UserBook() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }
}
9.	После создания класса модели необходимо создать интерфейс репозитория. Этот интерфейс должен расширять интерфейс JpaRepository, предоставляемый Spring Data JPA. Данный интерфейс определяет набор методов для выполнения операций CRUD (Create, Read, Update, Delete) над базой данных. Нам необходимо создать интерфейс репозитория для модели Book. 
Сначала создадим пакет repository:
 

Далее создаем интерфейсы
 


@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

}

@Repository
public interface UserBookRepository extends JpaRepository<UserBook, Long> {

}

В примере выше мы аннотировали интерфейс с помощью @Repository, чтобы указать, что это компонент Spring, управляющий взаимодействием с базой данных. Мы также расширили интерфейс JpaRepository и указали тип сущности (Book) и тип идентификатора (Long)(во втором репозитории тип сущности UserBook).
10.	Теперь, когда есть интерфейс репозитория,  можно использовать его на уровне сервисов. Уровень сервисов отвечает за реализацию бизнес-логики и использование репозитория для взаимодействия с базой данных. Создадим класс BookService, который будет использовать BookRepository для выполнения CRUD-операций с базой данных. Также создадим класс UserBookService, который будет использовать UserBookRepository. Сделаем это в пакете service.
 

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, Book book) {
        Book existingBook = bookRepository.findById(id).orElse(null);
        if (existingBook != null) {
            existingBook.setTitle(book.getTitle());
            existingBook.setAuthor(book.getAuthor());
            existingBook.setYearPublished(book.getYearPublished());
            return bookRepository.save(existingBook);
        } else {
            return null;
        }
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
}

Приведённый выше класс Java BookService предоставляет операции CRUD (создание, чтение, обновление, удаление) для сущности Book, используя интерфейс BookRepository из Spring Framework. Вот краткое описание методов:

–	getAllBooks(): возвращает список всех книг из репозитория.
–	getBookById(Long id): возвращает конкретную книгу по ее идентификатору из репозитория.
–	createBook(Book book): создает новую сущность книги в репозитории и возвращает ее.
–	updateBook(Long id, Book book): обновляет существующую сущность книги с заданным идентификатором и возвращает ее.
–	deleteBook(Long id): удаляет существующую сущность книги с заданным идентификатором из репозитория.
Аннотация @Autowired используется для внедрения зависимости bookRepository в класс BookService. Метод orElse(null) используется для обработки случая, когда книга с заданным идентификатором не найдена в репозитории, и в этом случае возвращает null.
В целом этот класс предоставляет простой интерфейс для взаимодействия с базой данных или другими механизмами сохранения для выполнения операций CRUD над сущностью Book.
Аналогично создадим класс UserBookService, который будет использовать UserBookRepository.

@Service
public class UserBookService {

    @Autowired
    private UserBookRepository userBookRepository;

    public List<UserBook> getAllUsersBooks() {
        return userBookRepository.findAll();
    }
    public UserBook createUserBook(UserBook userBook) {
        return userBookRepository.save(userBook);
    }
}

11.	После этого можно использовать уровень сервисов в контроллере для обработки HTTP-запросов и ответов. Контроллер отвечает за обработку входящих HTTP-запросов, вызов соответствующего метода сервиса и возврат ответа клиенту. Создадим класс BookController, который будет обрабатывать HTTP-запросы и использовать BookService для выполнения CRUD-операций в базе данных(также создадим класс UserBookController, который будет обрабатывать HTTP-запросы и использовать UserBookService )
Предварительно создадим пакет controller. Создадим класс BookController.
@RestController
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("")
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }


    @PostMapping("")
    public Book createBook(@RequestBody Book book) {
        return bookService.createBook(book);
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book book) {
        return bookService.updateBook(id, book);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
    }


}


Класс BookController — это класс Java, предоставляющий конечные точки REST API для сущности Book. Цель этого класса — сопоставлять входящие HTTP-запросы с методами, которые обрабатывают эти запросы и возвращают ответ. Давайте рассмотрим методы этого класса:
–	@GetMapping("") : этот метод сопоставляется с корневой конечной точкой /books и возвращает список всех книг, вызывая метод getAllBooks() класса BookService.
–	@GetMapping("/{id}") : этот метод сопоставляется с конечной точкой /books/{id} и возвращает конкретную книгу по её идентификатору, вызывая метод getBookById() класса BookService. Аннотация @PathVariable извлекает параметр id из URL-адреса запроса.
–	@PostMapping("") : этот метод сопоставляется с корневой конечной точкой /books и создаёт новую сущность «книга», вызывая метод createBook() класса BookService с телом запроса в качестве параметра Book. Аннотация @RequestBody используется для привязки тела запроса к параметру Book.
–	@PutMapping("/{id}") : этот метод сопоставляется с конечной точкой /books/{id} и обновляет существующую сущность книги с заданным идентификатором, вызывая метод updateBook() класса BookService с идентификатором и телом запроса в качестве параметров. Аннотация @PathVariable используется для извлечения параметра идентификатора из URL-адреса запроса, а аннотация @RequestBody — для привязки тела запроса к параметру книги.
–	@DeleteMapping("/{id}") : этот метод сопоставляется с конечной точкой /books/{id} и удаляет существующую сущность книги с заданным идентификатором, вызывая метод deleteBook() класса BookService. Аннотация @PathVariable извлекает параметр id из URL-адреса запроса.

Аннотация @Autowired используется для внедрения зависимости bookService в класс BookController, что позволяет нам вызывать методы из класса BookService для выполнения операций CRUD над сущностью Book.

В целом класс BookController предоставляет интерфейс REST API для взаимодействия с классом BookService и выполнения операций CRUD над сущностью Book.

Далее создадим класс UserBookController:
Далее создадим класс UserBookController
@RestController
@RequestMapping("/user_books")
public class UserBookController {

    @Autowired
    private UserBookService userbookService;
    @GetMapping("")
    public List<UserBook> getAllUserBooks() {
        return userbookService.getAllUsersBooks();
    }
    @PostMapping("")
    public UserBook createUserBook(@RequestBody UserBook userBook) {
        return userbookService.createUserBook(userBook);
    }
}

12.	Spring Boot позволяет определить конфигурацию базы данных в файле свойств. Этот файл обычно называется application.properties и находится в папке src/main/resources. В этом файле можно указать URL-адрес базы данных, имя пользователя, пароль и класс драйвера. Ниже приведён пример определения конфигурации базы данных в файле application.properties:
spring.application.name=Lab_5
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=12345
spring.main.allow-bean-definition-overriding=true
spring.jpa.hibernate.ddl-auto=update	

На сервере не надо создавать таблицы. После запуска приложения все таблицы будут созданы автоматически.
Также необходимо добавить зависимости в файл pom.xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>

</dependency>


 
13.	Чтобы запустить наше приложение, достаточно запустить метод main в классе Lab5Application.
Вид окна запуска приложения без ошибок:
 

В случае удачного запуска на сервере postgres будут созданы 2 новые таблицы.

Возможна ошибка
***************************
APPLICATION FAILED TO START
***************************

Description:

Parameter 0 of method entityManagerFactory in org.springframework.boot.autoconfigure.orm.jpa.JpaBaseConfiguration required a bean of type 'org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder' that could not be found.


Action:

Consider defining a bean of type 'org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder' in your configuration.

Тогда скопировать зависимости(с учетом, что имя проекта Lab_5)

<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.3</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.example</groupId>
    <artifactId>Lab_5</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Lab_5</name>
    <description>Lab_5</description>
    <url/>
    <licenses>
        <license/>
    </licenses>
    <developers>
        <developer/>
    </developers>
    <scm>
        <connection/>
        <developerConnection/>
        <tag/>
        <url/>
    </scm>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-community-dialects</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-jdbc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.6.0</version>
        </dependency>
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.41.2.2</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>

        </dependency>





    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>

14.	Выполним Post-запрос из Ide. Откроем класс BookController. Выполним запрос.
 
Заполните тело запроса(поле id не заполняем).
 
Убедиться, что код ответа 200. Добавьте несколько книг. 
15.	Выполним Get-запрос из IDE(выведем все книги из БД).
 
16.	Выполним Get-запрос из IDE (выведем книгe c id=2)
 
17.	 Выполним Post-запрос в связанную таблицу User_Book. Откроем класс UserBookController. Создадим запись в таблице.
 
18.	Выполним Get-запрос и выведем все записи таблицы User_Book.
 

Задание 2. Выполнить документирование SpringBoot API с помощью Swagger. 
Выполнение работы:
Документирование API позволяет клиентам API быстрее понять, как использовать сервисы. 
Swagger — это инструмент, который позволяет разработчикам описывать структуру своих API, а также генерировать интерактивную документацию, клиентские библиотеки и серверные модули для их реализации на различных языках.
Основой Swagger является спецификация OpenAPI (OAS), представляющая единый и чёткий способ описания REST API, включая эндпоинты, параметры, модели запросов и ответов и другие аспекты API.

1.	Для добавления Swagger в проект необходимо добавить соответствующие зависимости в pom.xml(если в задании 1 зависимости были скопированы из предложенного файла pom.xml, то зависимость уже добавлена):

<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version>
</dependency>

Swagger автоматически обнаруживает все контроллеры, отображая доступные HTTP-методы для каждого. Для каждого HTTP-метода доступна информация о статусе ответа, типе содержимого и параметрах.
После добавления зависимостей документация будет доступна по адресу: http://localhost:8080/swagger-ui/index.html, а спецификация OAS — по адресу: http://localhost:8080/v3/api-docs.
2.	Запустите приложение и перейдите по ссылке в браузере
http://localhost:8080/swagger-ui/index.html:
 
3.	Swagger также позволяет вызывать методы API через пользовательский интерфейс. Можно вызвать каждый метод с помощью пользовательского интерфейса. Выведем список всех книг.
  
Нажимаем на кнопку Try it out. Далее нажимаем Execute
 
Проверяет результат выполнения запроса.
 
По умолчанию, документация может выглядеть недостаточно информативно. Чтобы улучшить её, создадим конфигурационный класс Swagger — OpenApiConfig(в пакете config создадим класс OpenApiConfig
)
@OpenAPIDefinition(
        info = @Info(
                title = "BookStore System Api",
                description = "API системы магазина книг",
                version = "1.0.0"

                )
        )

public class OpenApiConfig {
    // Конфигурация для Swagger
}

 

Перезапустите приложение и посмотрите, что внешний вид заголовка изменен.
 
4.	Переопределим описания контроллеров, используя аннотацию @Tag.
Добавим аннотацию в классе UserController

@Tag(name = "book-controller", description = "Позволяет взаимодействовать с таблицей Книги")
 

Обновим страницу с документацией
 
5.	Для описания методов контроллеров используется аннотация @Operation. Она позволяет указать:
summary - краткое описание метода.
description - более развернутое описание.
Добавим аннотацию метода для создания книги: 

@Operation(
            summary = "Создание книги",
            description = "Позволяет создать новую книгу"
    )
 
Проверим, что описание метода появилось в документации.
 
Индивидуальные задания
