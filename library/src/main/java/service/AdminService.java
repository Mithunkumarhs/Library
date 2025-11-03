package service;

import dao.Checkoutrepo;
import dao.Reviewrepo;
import dao.bookrepo;
import entity.Book;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import request.AddBookRequest;

@Service
@Transactional
public class AdminService {

    private final bookrepo bookrepo;
    private final Reviewrepo reviewrepo;
    private final Checkoutrepo checkoutrepo;

    @Autowired
    public AdminService(dao.bookrepo bookrepo, Reviewrepo reviewrepo, Checkoutrepo checkoutrepo) {
        this.bookrepo = bookrepo;
        this.reviewrepo = reviewrepo;
        this.checkoutrepo = checkoutrepo;
    }

    private void updateBookQuantity(Long bookId, int change) throws Exception {
        Book book = bookrepo.findById(bookId)
                .orElseThrow(() -> new Exception("Book Not Found"));

        int newCopies = book.getCopies() + change;
        int newCopiesAvailable = book.getCopiesAvailable() + change;

        if(newCopies < 0 || newCopiesAvailable < 0){
            throw  new IllegalArgumentException("Can't reduce book quantity below zero.");
        }

        book.setCopies(newCopies);
        book.setCopiesAvailable(newCopiesAvailable);
        bookrepo.save(book);
    }

    public void increaseBookQuantity(Long bookId) throws Exception {
        updateBookQuantity(bookId, 1);
    }

    public void decreaseBookQuantity(Long bookId) throws Exception {
        updateBookQuantity(bookId, -1);
    }

    public void postBook(AddBookRequest addBookRequest){
        Book book = new Book();
        book.setTitle(addBookRequest.getTitle());
        book.setAuthor(addBookRequest.getAuthor());
        book.setDescription(addBookRequest.getDescription());
        book.setCopies(addBookRequest.getCopies());
        book.setCopiesAvailable(addBookRequest.getCopies());
        book.setCategory(addBookRequest.getCategory());
        book.setImg(addBookRequest.getImg());
        bookrepo.save(book);
    }

    public void deleteBook(Long bookId) throws Exception {
        if(!bookrepo.existsById(bookId)){
            throw new Exception("Book not Found");
        }

        checkoutrepo.deleteAllByBookId(bookId);
        reviewrepo.deleteAllByBookId(bookId);
        bookrepo.deleteById(bookId);
    }
}
