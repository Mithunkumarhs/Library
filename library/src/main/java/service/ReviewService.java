package service;

import dao.Reviewrepo;
import entity.Review;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import request.ReviewRequest;

import java.sql.Date;
import java.time.LocalDate;

@Service
@Transactional
public class ReviewService {

    private Reviewrepo reviewrepo;

    public ReviewService(Reviewrepo reviewrepo) {
        this.reviewrepo = reviewrepo;
    }

    public void postReview(String userEmail, ReviewRequest reviewRequest) throws Exception {
        Review validateReview = reviewrepo.findByUserEmailAndBookId(userEmail, reviewRequest.getBookId());
        if(validateReview != null){
            throw new Exception("Review already created");
        }

        Review review = new Review();
        review.setBookId(reviewRequest.getBookId());
        review.setRating(reviewRequest.getRating());
        review.setUserEmail(userEmail);

        if(reviewRequest.getReviewDescription().isPresent()){
            review.setReviewDescription(reviewRequest.getReviewDescription().map(
                    Object::toString
            ).orElse(null));
        }
        review.setData(Date.valueOf(LocalDate.now()));
        reviewrepo.save(review);
    }

    public Boolean userReviewListed(String userEmail, Long bookId){
        Review validateReview = reviewrepo.findByUserEmailAndBookId(userEmail, bookId);
        if(validateReview != null){
            return true;
        } else {
            return false;
        }
    }
}
