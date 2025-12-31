package se.lnu.os.ht25.a2.required;

import se.lnu.os.ht25.a2.provided.data.MemoryEvent;
import se.lnu.os.ht25.a2.provided.data.StrategyType;
import se.lnu.os.ht25.a2.provided.data.FreeMemoryChunk;
import se.lnu.os.ht25.a2.provided.abstract_.SimulationInstance;

import java.util.List;
import java.util.Queue;

public class SimulationInstanceImpl<Memory> extends SimulationInstance<Memory> {

    public SimulationInstanceImpl(Queue<MemoryEvent> simulationEvents,
                                  Memory memory,
                                  StrategyType strategyType){
        super(simulationEvents, memory, strategyType);
        /* TODO
            Structure your simulation class how you like and initialize it here. This is the only constructor allowed
            and should create a simulation that follows the given allocation strategy and operates on the given memory.
            The provided queue represents the sequence of events that will be simulated for the given memory.
            Feel free to add any variable or method you see fit for your implementation in this class or to create the
            needed additional classes inside the 'required' folder.
         */
    }

    @Override
    public void runAll() {
        /* TODO
             Implement the method to run all the remaining part of the simulation at once.
         */
        while (!getRemainingEvents().isEmpty()) {
            run(1);
        }
    }

    @Override
    public void run(int eventsNumber) {
        /* TODO
            Implement the method to simulate a fixed number of events. If the requested number exceeds the
            available events, just run the simulation until its end.
         */
        MemoryImpl memory = (MemoryImpl) getMemory();
        int events = Math.min(eventsNumber, getRemainingEvents().size());
        
        for (int i = 0; i < events; i++) {
            MemoryEvent event = getRemainingEvents().poll();
            
            if (event.getType() == MemoryEvent.EventType.ALLOCATE) {
                allocateProcess(event.getRelatedProcess(), memory);
            } else if (event.getType() == MemoryEvent.EventType.FREE) {
                deallocateProcess(event.getRelatedProcess().getProcessId(), memory);
            }
        }
    }

    /**
     * Allocates a process to memory using the selected strategy.
     */
    private void allocateProcess(se.lnu.os.ht25.a2.provided.data.Process process, MemoryImpl memory) {
        int processSize = process.getSizeInMemory();
        List<FreeMemoryChunk> holes = memory.holes();
        
        // Try to find a suitable hole
        FreeMemoryChunk selectedHole = findSuitableHole(holes, processSize);
        
        if (selectedHole != null) {
            // Allocate the process at the selected hole
            memory.allocateProcess(process, selectedHole.getLowAddress());
        } else if (memory.totalFreeMemory() >= processSize) {
            // Memory is fragmented, try compacting
            memory.compact();
            holes = memory.holes();
            selectedHole = findSuitableHole(holes, processSize);
            
            if (selectedHole != null) {
                memory.allocateProcess(process, selectedHole.getLowAddress());
            } else {
                getRejectedProcesses().add(process);
            }
        } else {
            // Not enough total free memory
            getRejectedProcesses().add(process);
        }
    }

    /**
     * Finds a suitable hole for allocation based on the strategy.
     */
    private FreeMemoryChunk findSuitableHole(List<FreeMemoryChunk> holes, int processSize) {
        FreeMemoryChunk suitable = null;
        
        switch (getStrategyType()) {
            case FIRST_FIT:
                // Find first hole from address 0 that fits the process
                for (FreeMemoryChunk hole : holes) {
                    if (hole.getSize() >= processSize) {
                        return hole;
                    }
                }
                break;
                
            case BEST_FIT:
                // Find hole with the smallest size that fits, with lowest address as tiebreaker
                for (FreeMemoryChunk hole : holes) {
                    if (hole.getSize() >= processSize) {
                        if (suitable == null || 
                            hole.getSize() < suitable.getSize() ||
                            (hole.getSize() == suitable.getSize() && hole.getLowAddress() < suitable.getLowAddress())) {
                            suitable = hole;
                        }
                    }
                }
                return suitable;
                
            case WORST_FIT:
                // Find hole with the largest size that fits, with lowest address as tiebreaker
                for (FreeMemoryChunk hole : holes) {
                    if (hole.getSize() >= processSize) {
                        if (suitable == null || 
                            hole.getSize() > suitable.getSize() ||
                            (hole.getSize() == suitable.getSize() && hole.getLowAddress() < suitable.getLowAddress())) {
                            suitable = hole;
                        }
                    }
                }
                return suitable;
        }
        
        return suitable;
    }

    /**
     * Deallocates a process from memory and coalesces adjacent free spaces.
     */
    private void deallocateProcess(int processId, MemoryImpl memory) {
        memory.deallocateProcess(processId);
    }
}
