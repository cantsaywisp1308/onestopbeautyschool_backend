package com.example.OneStopBeautySchoolProject.services;

import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.util.HashMap;
import java.util.Map;

@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${server.servlet.context-path:/}")
    private String contextPath;

    @Value("${client.base.url:https://onestopbeautyschool.org}")
    private String clientBaseUrl; 

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    public String createCheckoutSession(Long courseId, String courseTitle, double price, String studentEmail) throws Exception {
        return createCheckoutSession(courseId, courseTitle, price, studentEmail, null);
    }

    public String createCheckoutSession(Long courseId, String courseTitle, double price, String studentEmail, Long pricingOptionId) throws Exception {
        // Stripe expects amounts in cents
        long amountInCents = (long) (price * 100);

        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(clientBaseUrl + "/student?payment=success&session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(clientBaseUrl + "/programs?payment=cancelled")
                .setCustomerEmail(studentEmail)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(courseTitle)
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                // We store the Course ID and Student Email in metadata so we can use it in the Webhook
                .putMetadata("courseId", String.valueOf(courseId))
                .putMetadata("studentEmail", studentEmail);

        if (pricingOptionId != null) {
            builder.putMetadata("pricingOptionId", String.valueOf(pricingOptionId));
        }

        Session session = Session.create(builder.build());
        return session.getUrl();
    }
}
