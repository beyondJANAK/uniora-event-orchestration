//package com.uniora.shared_library.utils.handler;
//
//import com.google.gson.Gson;
//import com.uniora.shared_library.dto.res.GlobalApiRes;
//import com.uniora.shared_library.exception.ApiException;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpStatus;
//import reactor.core.publisher.Mono;
//
//import java.util.function.Supplier;
//
//@Slf4j
//public class WebClientResHandler {
//    private WebClientResHandler(){}
//    private static final Gson gson = new Gson();
//
//    public static <T> T handleCommunicationResponse(Supplier<Mono<GlobalApiRes<T>>> requestSupplier) {
//       return handleResponse(requestSupplier);
//    }
//
//    public static <T> T handleAuthResponse(Supplier<Mono<GlobalApiRes<T>>> requestSupplier) {
//       return handleResponse(requestSupplier);
//    }
//
//    public static <T> T handleDocumentResponse(Supplier<Mono<GlobalApiRes<T>>> requestSupplier) {
//        return handleResponse(requestSupplier);
//    }
//
//    public static <T> T handleLalpurjaResponse(Supplier<Mono<GlobalApiRes<T>>> requestSupplier) {
//        return handleResponse(requestSupplier);
//    }
//
//    private static <T> T handleResponse(Supplier<Mono<GlobalApiRes<T>>> requestSupplier) {
//        try {
//            GlobalApiRes<T> response = requestSupplier.get().block();
//            if (response == null || !response.isSuccess()) {
//                throw new ApiException("", HttpStatus.INTERNAL_SERVER_ERROR);
//            }
//            return response.getData();
//        } catch (WebClientResponseException ex) {
//            GlobalApiResponse<?> errorResponse = gson.fromJson(ex.getResponseBodyAsString(), GlobalApiResponse.class);
//            HttpStatus status = HttpStatus.resolve(Integer.parseInt(errorResponse.getResponseCode()));
//            if (status == null) {
//                status = HttpStatus.INTERNAL_SERVER_ERROR;
//            }
//            throw new ApiException(errorResponse.getMessage(), status);
//        } catch (Exception ex) {
//            throw new ApiException(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
//}
