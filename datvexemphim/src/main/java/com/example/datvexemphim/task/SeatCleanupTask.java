package com.example.datvexemphim.task;

import com.example.datvexemphim.entity.ChairRoom;
import com.example.datvexemphim.repository.ChairRoomRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SeatCleanupTask {
    @Autowired
    private ChairRoomRepository chairRoomRepository;

    @Scheduled(fixedRate = 60000) // Chạy mỗi phút 1 lần
    @Transactional
    public void releaseSeats() {
        LocalDateTime limit = LocalDateTime.now().minusMinutes(15);
        // Tìm ghế status=2 và holdTime < thời gian hiện tại - 15p
        List<ChairRoom> expiredSeats = chairRoomRepository.findAllByStatusAndHoldTimeBefore(2, limit);

        for (ChairRoom seat : expiredSeats) {
            seat.setStatus(0);
            seat.setHoldTime(null);
        }
        chairRoomRepository.saveAll(expiredSeats);
    }
}
