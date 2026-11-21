package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.data.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.ArrayList;
import java.util.Optional;


//public interface GameRepository extends JpaRepository<UserEntity, Long> {
//    Optional<ArrayList<CellType>> changeGameGrid(
//            Long gameSessionId,
//            ArrayList<CellType> gameGrid
//            );
//
//    Optional<ArrayList<CellType>> sendCurrentGameGrid(
//            Long gameSessionId,
//            ArrayList<CellType> gameGrid
//    );
//}