package service;

import dao.Messagerepo;
import entity.Message;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import request.AdminQuestionRequest;

import java.util.Optional;

@Service
@Transactional
public class MessageService {

    private Messagerepo messagerepo;

    @Autowired
    public MessageService(Messagerepo messagerepo) {
        this.messagerepo = messagerepo;
    }

    public void postMessage(Message messageRequest, String userEmail){
        Message message = new Message(messageRequest.getTitle(), messageRequest.getQuestion());
        message.setUserEmail(userEmail);
        messagerepo.save(message);
    }

    public void putMessage(AdminQuestionRequest adminQuestionRequest, String userEmail) throws  Exception {
        Optional<Message> message = messagerepo.findById(adminQuestionRequest.getId());
        if(!message.isPresent()){
            throw new Exception("Message not Found");
        }

        message.get().setAdminEmail(userEmail);
        message.get().setResponse(adminQuestionRequest.getResponse());
        message.get().setClosed(true);
        messagerepo.save(message.get());
    }
}
