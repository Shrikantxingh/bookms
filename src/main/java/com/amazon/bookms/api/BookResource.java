package com.amazon.bookms.api;

import com.amazon.bookms.domain.Fee;
import com.amazon.bookms.domain.FeePaymentRequest;
import com.amazon.bookms.domain.Book;
import com.amazon.bookms.repo.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/books")
public class BookResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookResource.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${fee.service.url}")
    private String feeServiceUrl;
    @Autowired
    private BookRepository repo;

    @GetMapping
    public List<Book> getAllBooks() {
        LOGGER.info("Fetching all books from the database");
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Integer id) {
        LOGGER.info("Fetch a single student by Id from database", id);

        Optional<Book> bookFound = repo.findById(id);
        if(bookFound.isEmpty()) { // 404 http status code
            LOGGER.error("Book not found with Id {}", id);
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bookFound.get()); // 200 http status code
    }

    @PostMapping
    public ResponseEntity<Book> addStudent(@RequestBody Book newBook) {
        newBook.setBookId(null);
        LOGGER.info("Adding new book in the database");
        Book savedBook = repo.save(newBook);
        //201 http status code
        return ResponseEntity.created(URI.create(savedBook.getBookId().toString())).body(savedBook);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
        LOGGER.info("Deleting a book with ID {}: " + id);
        Optional<Book> studentFound = repo.findById(id);

        if(studentFound.isEmpty()) {
            LOGGER.warn("Book with ID {}: " + id + " not found");
            return ResponseEntity.notFound().build();
        }
       // student with the mentioned id found. hence deleting that student
        repo.deleteById(id);
        LOGGER.info("Deleted the Book with ID {}: " + id);
        return ResponseEntity.noContent().build(); //204 HTTP status code
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Integer id, @RequestBody Book updatedBookDetails) {
        LOGGER.info("Updating a Book with Book ID {}: " + id);

        Optional<Book> bookFound = repo.findById(id);

        if(bookFound.isEmpty()) {
            LOGGER.warn("Book with Book ID {}: " + id + " not found");
            return ResponseEntity.notFound().build();
        }

        Book existingBook = bookFound.get();
        // Updating the properties of the existing book with the
        // ones received from the updated book information
        existingBook.setName(updatedBookDetails.getName());

        Book savedStudent = repo.save(existingStudent);
        LOGGER.info("Updated student with ID {}: " + id);

        return ResponseEntity.ok(savedStudent);
    }

    @GetMapping("/{studentId}/getFeesPaid")
    public ResponseEntity<List<Fee>> getFeesByStudentId(@PathVariable Integer studentId) {
        String url = feeServiceUrl + "/fees/" + studentId;
        ResponseEntity<Fee[]> responseEntity = restTemplate.getForEntity(url, Fee[].class);

        if (!responseEntity.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.notFound().build();
        }

        List<Fee> fees = List.of(responseEntity.getBody());
        return ResponseEntity.ok(fees);
    }

    @PostMapping("/{studentId}/payFees")
    public ResponseEntity<Fee> payFeesForStudent(@PathVariable Integer studentId, @RequestBody FeePaymentRequest feePaymentRequest) {
        String url = feeServiceUrl + "/fees/" + studentId + "/payFees";
        Fee feeRequest = new Fee();
        feeRequest.setId(feePaymentRequest.getId());
        feeRequest.setStudentId(studentId);
        feeRequest.setAmountPaid(feePaymentRequest.getAmountPaid());

        ResponseEntity<Fee> responseEntity = restTemplate.postForEntity(url, feeRequest, Fee.class);

        if (!responseEntity.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.notFound().build();
        }

        Fee paidFee = responseEntity.getBody();
        return ResponseEntity.status(201).body(paidFee);
    }

}
