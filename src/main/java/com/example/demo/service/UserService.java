package com.example.demo.service;

import com.example.demo.dto.UserDto;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Page<UserDto> findAll(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return page.map(UserMapper::toDto);
    }

    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id).map(UserMapper::toDto);
    }

    public UserDto save(UserDto dto) {
        User user = UserMapper.toEntity(dto);
        System.out.println("准备保存用户: " + dto);
        
        User saved = userRepository.save(user);
        System.out.println("用户保存成功: " + saved);
        
        return UserMapper.toDto(saved);
    }

    public Optional<UserDto> update(Long id, UserDto payload) {
        return userRepository.findById(id).map(existing -> {
            existing.setName(payload.getName());
            existing.setEmail(payload.getEmail());
            existing.setAge(payload.getAge());
            existing.setRole(payload.getRole());
            User updated = userRepository.save(existing);
            return UserMapper.toDto(updated);
        });
    }

    public boolean deleteById(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }
}