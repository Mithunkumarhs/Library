package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import service.AdminService;
import utils.ExtractJWT;
import Exception.UnauthorizedAccessException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PutMapping("/secure/increase/book/quantity")
    public void increaseBookQuantity(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        verifyAdminAccess(token);
        adminService.increaseBookQuantity(bookId);
    }

    @PutMapping("/secure/decrease/book/quantity")
    public void decreaseBookQuantity(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        verifyAdminAccess(token);
        adminService.decreaseBookQuantity(bookId);
    }

    @PostMapping("/secure/add/book")
    public void addBook(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        verifyAdminAccess(token);
        adminService.deleteBook(bookId);
    }

    @DeleteMapping
    public void deleteBook(@RequestHeader("Authorization") String token, @RequestParam Long bookId) throws Exception {
        verifyAdminAccess(token);
        adminService.deleteBook(bookId);
    }

    private void verifyAdminAccess(String token){
        String userType = ExtractJWT.payloadJWTExtraction(token, "userType");

        if(userType == null || !userType.equals("admin")){
            throw new UnauthorizedAccessException("Access Denied.");
        }
    }
}
