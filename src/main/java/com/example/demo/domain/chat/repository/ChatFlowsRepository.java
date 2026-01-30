package com.example.demo.domain.chat.repository;

import com.example.demo.domain.chat.entity.ChatFlows;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatFlowsRepository extends JpaRepository<ChatFlows, Long>, ChatFlowsRepositoryCustom {

}
