package com.example.example.controller

import com.example.example.dto.GreetingMain
import com.example.example.dto.GreetingUser
import com.example.example.dto.UserData
import com.example.example.repository.InMemoryUserRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/greeting")
class HelloController(
    private val userRepository: InMemoryUserRepository
) {

    @GetMapping
    fun hello(@RequestParam(required = false) id: UUID?): ResponseEntity<Any> {
        if (id == null) {
            return ResponseEntity.ok(GreetingMain())
        }

        val user = userRepository.findById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        return ResponseEntity.ok(user)
    }

    @PostMapping
    fun createGreeting(@RequestBody(required = true) user: UserData): ResponseEntity<GreetingUser> {
        val id = UUID.randomUUID()
        userRepository.save(id, user)

        val response = GreetingUser(
            text = "Hello, ${user.name} ${user.surname}",
            id = id
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable(required = true) id: UUID): ResponseEntity<UserData> {
        val user = userRepository.findById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        return ResponseEntity.ok(user)
    }
}