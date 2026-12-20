package feedbackservice;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class FeedbackController{
    private final FeedbackRepository repository;

    public FeedbackController(FeedbackRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/feedback")
    public  ResponseEntity<?> saveFeedback(@RequestBody Feedback feedback){
        Feedback saved = repository.save(feedback);
        return  ResponseEntity.created(URI.create("/feedback/" + saved.getId())).build();
    }
    @GetMapping("/feedback/{id}")
    public ResponseEntity<Feedback> findFeedbackById(@PathVariable String id){
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // required = false means each parameter is optional. If it's missing, the variable is
    //  null. rating is an Integer rather than int, because an int can't be null.
    @GetMapping("/feedback")
    public FeedbackPage findAllFeedback(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int perPage,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String customer,
            @RequestParam(required = false) String product,
            @RequestParam(required = false) String vendor){

        if (page < 1) page = 1;
        if (perPage < 5 || perPage > 20) perPage = 10;

        // Probe: only the fields that are set (not null) are used as filters
        Feedback probe = new Feedback();
        probe.setRating(rating);
        probe.setCustomer(customer);
        probe.setProduct(product);
        probe.setVendor(vendor);
        Example<Feedback> example = Example.of(probe);

        Pageable pageable = PageRequest.of(page - 1, perPage,
                Sort.Direction.DESC, "id");
        Page<Feedback> result = repository.findAll(example, pageable);
        return new FeedbackPage(
                result.getTotalElements(),
                result.isFirst(),
                result.isLast(),
                result.getContent()
        );

    }






}
