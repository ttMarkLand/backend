//package com.example.demo.domain.user.Mapper;
//
//import com.example.demo.base.enums.OAuthProvider;
//import com.example.demo.domain.user.dto.Oauth2UserInfoReq;
//import com.example.demo.domain.user.utils.Attrs;
//
//import java.util.Map;
//
//public class GoogleUserInfoMapper implements OAuth2UserInfoMapper {
//    @Override
//    public OAuthProvider provider() {
//        return OAuthProvider.GOOGLE;
//    }
//
//    @Override
//    public Oauth2UserInfoReq map(Map<String, Object> attributes, Map<String, Object> idTokenClaims) {
//        Map<String, Object> src = (idTokenClaims != null) ? idTokenClaims : attributes;
//
//        String sub = Attrs.asString(src.get("sub"));
//        if (sub == null) throw new IllegalStateException("google sub is missing");
//
//        String email = Attrs.asString(src.get("email"));
//        Boolean verified = bool(src.get("email_verified"));
//
//        String name = Attrs.asString(src.get("name"));
//
//        return new Oauth2UserInfoReq(OAuthProvider.GOOGLE, sub, email, verified, name);
//    }
//
//    private Boolean bool(Object v) {
//        if (v == null) return null;
//        if (v instanceof Boolean b) return b;
//        return Boolean.parseBoolean(v.toString());
//    }
//}
