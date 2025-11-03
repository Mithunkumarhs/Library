package utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Base64;
import java.util.Map;

public class ExtractJWT {

    public static String payloadJWTExtraction(String token, String extractionKey) {
        try {
            //Remove "Bearer"
            if(token.startsWith("Bearer ")){
                token = token.substring(7);
            }

            String[] s = token.split("\\.");
            if(s.length < 2){
                throw new IllegalAccessException("Invaild JWT token");
            }

            //Decode
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payloadJson = new String(decoder.decode(s[1]));

            //Json payload into map
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> payloadMap = objectMapper.readValue(payloadJson, Map.class);

            //Extarction
            Object extractedValue = payloadMap.get(extractionKey);
            return extractedValue != null ? extractedValue.toString() : null;

        } catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
