//package com.uniora.shared_library.utils.builder;
//
//import com.ch.lalpurja.dto.communication.MailReq;
//import com.ch.lalpurja.dto.communication.ReceiverDetails;
//import com.ch.lalpurja.enums.base.Message;
//import com.ch.lalpurja.exception.BadRequestException;
//import org.springframework.core.io.InputStreamResource;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Optional;
//
//public class FormDataBuilder {
//
//    public static MultiValueMap<String, Object> buildCommunicationReq(MailReq mailReq) {
//        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
//        formData.add("body", mailReq.getBody());
//        formData.add("template", String.valueOf(mailReq.isTemplate()));
//        formData.add("subject", mailReq.getSubject());
//        formData.add("recipientsType", mailReq.getRecipientsType());
//
//        Optional.ofNullable(mailReq.getReceiverAddress()).ifPresent(receivers -> {
//            for (int i = 0; i < receivers.size(); i++) {
//                ReceiverDetails receiver = receivers.get(i);
//                formData.add(String.format("receiverAddress[%d].receiverAddress", i), receiver.getReceiverAddress());
//
//                int index = i;
//                Optional.ofNullable(receiver.getReplacingParams()).orElseGet(HashMap::new)
//                        .forEach((key, value) -> formData.add(String.format("receiverAddress[%d].replacingParams[%s]", index, key), value));
//            }
//        });
//        Optional.ofNullable(mailReq.getAttachments()).ifPresent(attachments ->
//                attachments.forEach(file -> formData.add("attachments", file))
//        );
//        return formData;
//    }
//
//    public static MultiValueMap<String, Object> buildDocumentReq(List<MultipartFile> files) {
//        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
//
//        files.forEach(file -> {
//            try {
//                InputStreamResource resource = new InputStreamResource(file.getInputStream()) {
//                    @Override
//                    public String getFilename() {
//                        return file.getOriginalFilename();
//                    }
//
//                    @Override
//                    public long contentLength() throws IOException {
//                        return file.getSize();
//                    }
//                };
//                formData.add("files", resource);
//            } catch (IOException ex) {
//                throw new BadRequestException(Message.INTERNAL_SERVER_ERROR, ex);
//            }
//        });
//        return formData;
//    }
//}
