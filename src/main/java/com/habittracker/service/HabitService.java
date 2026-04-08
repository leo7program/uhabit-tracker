package com.habittracker.service;

import com.habittracker.model.Habit;
import com.habittracker.model.User;
import com.habittracker.repository.HabitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HabitService {

    private final HabitRepository habitRepository;

    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    public List<Habit> getHabitsByUser(User user) {
        return habitRepository.findByUser(user);
    }

    public void addHabit(String name, String time, String category, User user) {
        Habit habit = new Habit();
        habit.setName(name);
        habit.setTime(time);
        habit.setCategory(category);
        habit.setUser(user);
        habitRepository.save(habit);
    }

    public void toggleHabit(Long id, User user) {
        habitRepository.findByIdAndUser(id, user).ifPresent(h -> {
            h.setDone(!h.isDone());
            habitRepository.save(h);
        });
    }

    public void deleteHabit(Long id, User user) {
        habitRepository.findByIdAndUser(id, user).ifPresent(habitRepository::delete);
    }
}