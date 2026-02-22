package com.trading.service;

import com.trading.model.User;
import com.trading.utils.VerificationType;

public interface UserService {

    User findByEmail(String username);

    User findByUserProfileByJwtToken(String jwtToken) throws Exception;

    User findUserById(Long userId);

    User enableTwoFactorAuth(VerificationType verificationType,String sendTo,User user);

    User updatePassword(User user, String newPassword);


}
