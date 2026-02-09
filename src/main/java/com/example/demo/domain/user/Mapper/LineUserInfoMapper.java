//package com.example.demo.domain.user.Mapper;
//
//import com.example.demo.base.enums.OAuthProvider;
//import com.example.demo.domain.user.dto.Oauth2UserInfoReq;
//import com.example.demo.domain.user.utils.Attrs;
//
//import java.util.Map;
//
//public class LineUserInfoMapper implements OAuth2UserInfoMapper {
//
//    @Override
//    public OAuthProvider provider() {
//        return OAuthProvider.LINE;
//    }
//
//    @Override
//    public Oauth2UserInfoReq map(Map<String, Object> attributes, Map<String, Object> idTokenClaims) {
//        Map<String, Object> src = (idTokenClaims != null) ? idTokenClaims : attributes;
//
//        String sub = Attrs.asString(src.get("sub"));
//        if (sub == null) {
//            // 혹시 attributes에 userId 같은 키로 오는 환경이면 여기도 fallback 추가 가능
//            throw new IllegalStateException("line sub is missing");
//        }
//
//        // 정책: LINE email은 null 허용(있어도 굳이 쓰고 싶으면 아래 주석 해제)
//        String email = Attrs.asString(src.get("email")); // Attrs.asString(src.get("email")); 안되면 null
//
//        String name = Attrs.asString(src.get("name"));
//
//        return new Oauth2UserInfoReq(OAuthProvider.LINE, sub, email, false, name);
//    }
//}
