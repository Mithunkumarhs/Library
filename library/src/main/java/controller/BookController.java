package controller;

import entity.Book;
import org.springframework.web.bind.annotation.*;
import response.ShelfCurrentLoansResponse;
import service.bookService;
import utils.ExtractJWT;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final bookService bookService;


    public BookController(service.bookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/secure/currentloans")
    public List<ShelfCurrentLoansResponse> getCurrentLoans(@RequestHeader("Authorization") String token) throws Exception {
        String userEmail = extractUserEmail(token);
        return bookService.currentLoans(userEmail);
    }

    @GetMapping("/secure/currentloans/count")
    public List<ShelfCurrentLoansResponse> getCurrentLoansCount(@RequestHeader("Authorization") String token) throws Exception {
        String userEmail = extractUserEmail(token);
        return bookService.currentLoans(userEmail);
    }

    @GetMapping("/secure/ischeckedout/byuser")
    public Boolean isBookCheckedOutByUser(@RequestHeader("Authorization") String token,
                                          @RequestParam Long bookId) {
        String userEmail = extractUserEmail(token);
        return bookService.checkoutBookByUser(userEmail, bookId);
    }

    @PutMapping("/secure/checkout")
    public Book checkoutBook(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        String userEmail = extractUserEmail(token);
        return bookService.checkoutBook(userEmail, bookId);
    }

    @PutMapping("/secure/return")
    public void returnBook(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        String userEmail = extractUserEmail(token);
        bookService.returnBook(userEmail, bookId);
    }

    public void renewLoan(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        String userEmail = extractUserEmail(token);
        service.bookService.renewLoan(userEmail, bookId);
    }

    private String extractUserEmail(String token){
        return ExtractJWT.payloadJWTExtraction(token, "sub");
    }
}
