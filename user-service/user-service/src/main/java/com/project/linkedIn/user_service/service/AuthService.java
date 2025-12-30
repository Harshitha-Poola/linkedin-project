package com.project.linkedIn.user_service.service;

import com.project.linkedIn.user_service.dto.LoginRequestDto;
import com.project.linkedIn.user_service.dto.SignUpRequestDto;
import com.project.linkedIn.user_service.dto.UserDto;
import com.project.linkedIn.user_service.entity.User;
import com.project.linkedIn.user_service.exception.BadRequestException;
import com.project.linkedIn.user_service.exception.ResourceNotFoundException;
import com.project.linkedIn.user_service.repository.UserRepository;
import com.project.linkedIn.user_service.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final JwtService jwtService;

    public UserDto createSignUp(SignUpRequestDto signUpRequestDto) {
        boolean exists=userRepository.existsByEmail(signUpRequestDto.getEmail());
        if(exists){
            throw new BadRequestException("User alreadyExists cannot signup again");
        }
       User user=modelMapper.map(signUpRequestDto,User.class);
       user.setPassword(PasswordUtils.hashPassword(signUpRequestDto.getPassword()));
       User savedUser=userRepository.save(user);
       return modelMapper.map(savedUser,UserDto.class);

    }

    public String login(LoginRequestDto loginRequestDto) {
        User user=userRepository
                .findByEmail(loginRequestDto.getEmail()).orElseThrow(()->new ResourceNotFoundException("user not found with this email"+loginRequestDto.getEmail()));
        boolean isPasswordMatch=PasswordUtils.checkPassword(loginRequestDto.getPassword(),user.getPassword());
        if(!isPasswordMatch){
           throw new BadRequestException("incorrect password");
        }

            return jwtService.generateAccessToken(user);

    }
}
