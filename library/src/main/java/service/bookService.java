package service;

import dao.Checkoutrepo;
import dao.Historyrepo;
import dao.bookrepo;
import entity.History;
import entity.Book;
import entity.checkout;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import response.ShelfCurrentLoansResponse;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class bookService {

    private bookrepo bookrepo;

    private static Checkoutrepo checkoutrepo;

    private Historyrepo historyrepo;

    public bookService(bookrepo bookrepo, Checkoutrepo checkoutrepo, Historyrepo historyrepo) {
        this.bookrepo = bookrepo;
        this.checkoutrepo = checkoutrepo;
        this.historyrepo = historyrepo;
    }

    public Book checkoutBook (String userEmail, Long bookId) throws Exception{

        Optional<Book> book = bookrepo.findById(bookId);

        checkout  validateCheckout = checkoutrepo.findByUserEmailAndBookId(userEmail, bookId);

        if(!book.isPresent() || validateCheckout != null || book.get().getCopiesAvailable() <= 0){
            throw new Exception("Book doesn't exist or already checked out by user");
        }

        book.get().setCopiesAvailable(book.get().getCopiesAvailable() - 1);
        bookrepo.save(book.get());

        checkout checkout = new checkout(
                userEmail,
                LocalDate.now().toString(),
                LocalDate.now().plusDays(7).toString(),
                book.get().getId()
        );

        checkoutrepo.save(checkout);

        return book.get();
    }

    public Boolean checkoutBookByUser(String userEmail, Long bookId){
        checkout validateCheckout = checkoutrepo.findByUserEmailAndBookId(userEmail, bookId);
        if(validateCheckout != null){
            return true;
        }else {
            return false;
        }
    }

    public List<ShelfCurrentLoansResponse> currentLoans(String userEmail) throws Exception {
        List<ShelfCurrentLoansResponse> shelfCurrentLoansResponses = new ArrayList<>();

        List<checkout> checkoutList = checkoutrepo.findBooksByUserEmail(userEmail);
        List<Long> bookIdList = new ArrayList<>();

        for (checkout i : checkoutList){
            bookIdList.add(i.getBookId());
        }
        List<Book> Books = bookrepo.findBookByBookIds(bookIdList);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (Book book : Books){
            Optional<checkout> checkout = checkoutList.stream()
                    .filter(x -> x.getBookId() == book.getId())
                    .findFirst();

            if(checkout.isPresent()){
                Date d1 = sdf.parse(checkout.get().getReturnDate());
                Date d2 = sdf.parse(LocalDate.now().toString());

                TimeUnit time = TimeUnit.DAYS;

                long diffrence_In_Time = time.convert(d1.getTime() - d2.getTime(), TimeUnit.MILLISECONDS);

                shelfCurrentLoansResponses.add(new ShelfCurrentLoansResponse(book, (int) diffrence_In_Time));
            }
        }

        return shelfCurrentLoansResponses;
    }

    public void returnBook (String userEmail, Long bookId) throws Exception{

        Optional<Book> book = bookrepo.findById(bookId);

        checkout validateCheckout = checkoutrepo.findByUserEmailAndBookId(userEmail, bookId);

        if(!book.isPresent() || validateCheckout == null){
            throw new Exception("Book doesn't exist or not checked by user ");
        }

        book.get().setCopiesAvailable(book.get().getCopiesAvailable() + 1);

        bookrepo.save(book.get());
        checkoutrepo.deleteById(validateCheckout.getId());

        History history = new History(
                userEmail,
                validateCheckout.getCheckoutDate(),
                LocalDate.now().toString(),
                book.get().getTitle(),
                book.get().getAuthor(),
                book.get().getDescription(),
                book.get().getImg()
        );

        historyrepo.save(history);
    }

    public static void renewLoan(String userEmail, Long bookId) throws Exception{
        checkout validateCheckout = checkoutrepo.findByUserEmailAndBookId(userEmail, bookId);

        if(validateCheckout == null){
            throw new Exception("Book doesn't exist or not checkedmout by user");
        }

        SimpleDateFormat ssdf = new SimpleDateFormat("yyyy-MM-dd");

        Date d1 = ssdf.parse(validateCheckout.getReturnDate());
        Date d2 = ssdf.parse(LocalDate.now().toString());

        if(d1.compareTo(d2) > 0 || d1.compareTo(d2) == 0){
            validateCheckout.setReturnDate(LocalDate.now().plusDays(7).toString());
            checkoutrepo.save(validateCheckout);
        }
    }

}
