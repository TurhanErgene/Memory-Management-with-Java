package se.lnu.os.ht25.a2.required;

import se.lnu.os.ht25.a2.provided.data.AllocatedMemoryChunk;
import se.lnu.os.ht25.a2.provided.data.FreeMemoryChunk;
import se.lnu.os.ht25.a2.provided.abstract_.Memory;

import java.util.ArrayList;
import java.util.List;

public class MemoryImpl extends Memory {
    private final List<AllocatedMemoryChunk> allocatedChunks;

    public MemoryImpl(int size){
        super(size);
        /* TODO
            Structure your memory how you like and initialize it here. This is the only constructor allowed and
            should create an empty memory of the given size. Feel free to add any variable or method you see
            fit for your implementation in this class or to create the needed additional classes inside the 'required'
            folder.
         */
        this.allocatedChunks = new ArrayList<>();
    }

    @Override
    public boolean containsProcess(int processId) {
        /* TODO
            Replace this return statement with the method that checks if a process with the specific processId
            is allocated in the memory.
         */
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            if (chunk.getProcess().getProcessId() == processId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int processSize(int processId) {
        /* TODO
            Replace this return statement with the method that returns the size of the process with processId
            in the memory, 0 if none of the allocated processes have that ID.
         */
        // Iterate through allocated chunks to find the process size
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            if (chunk.getProcess().getProcessId() == processId) {
                return chunk.getSize();
            }
        }
        return 0;
    }

    @Override
    public AllocatedMemoryChunk getProcessChunk(int processId) {
        /* TODO
            Replace this return statement with the method that returns an AllocatedMemoryChunk instance related to
            the process in memory with processId. Return null if such a processId is not allocated.
         */
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            if (chunk.getProcess().getProcessId() == processId) {
                return chunk;
            }
        }
        return null;
    }

    @Override
    public List<Integer> contiguousProcesses(int processId) {
        /* TODO
            Replace this return statement with the method that returns a List containing all the IDs of contiguous
            processes to the one that has processId (min. 0 if the process is stored between two holes in the memory
            and max. 2 if the process is stored immediately after a process and immediately before another process in
            the memory). In the case of no contiguous processes or if no process with processId is stored in the memory,
            return an empty List.
         */
        List<Integer> contiguous = new ArrayList<>();
        AllocatedMemoryChunk targetChunk = getProcessChunk(processId);
        
        if (targetChunk == null) {
            return contiguous;
        }
        
        // Check for process before (high address + 1 = target low address)
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            if (chunk.getHighAddress() + 1 == targetChunk.getLowAddress()) {
                contiguous.add(chunk.getProcess().getProcessId());
            }
        }
        
        // Check for process after (target high address + 1 = low address)
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            if (targetChunk.getHighAddress() + 1 == chunk.getLowAddress()) {
                contiguous.add(chunk.getProcess().getProcessId());
            }
        }
        
        return contiguous;
    }

    @Override
    public int totalFreeMemory() {
        /* TODO
            Replace this return statement with the method that returns the total free memory. If the memory is full,
            return 0.
         */
        int used = 0;
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            used += chunk.getSize();
        }
        return getSize() - used;
    }

    @Override
    public int largestHoleSize() {
        /* TODO
            Replace this return statement with the method that returns the size of the largest hole in the memory.
            If the memory is full, return 0.
         */
        List<FreeMemoryChunk> freeChunks = holes();
        if (freeChunks.isEmpty()) {
            return 0;
        }
        
        int maxSize = 0;
        for (FreeMemoryChunk chunk : freeChunks) {
            maxSize = Math.max(maxSize, chunk.getSize());
        }
        return maxSize;
    }

    @Override
    public List<FreeMemoryChunk> holes() {
        /* TODO
            Replace this return statement with the method that returns the List of FreeMemoryChunk instances
            corresponding to the free slots (holes) in the memory. Make sure that you don't split any hole in two
            or more consecutive FreeMemoryChunks (e.g., if the memory is free in the 0-199 address range, returning
            one FreeMemoryChunk for the 0-99 range and another for the 100-199 range will be considered an error,
            while returning a single FreeMemoryChunk for the 0-199 range is the only correct solution). If the
            memory is full, return an empty List.
         */
        List<FreeMemoryChunk> freeChunks = new ArrayList<>();
        
        if (allocatedChunks.isEmpty()) {
            // All memory is free
            freeChunks.add(new FreeMemoryChunk(0, getSize() - 1));
            return freeChunks;
        }
        
        // Sort allocated chunks by low address to ensure we process them in order
        List<AllocatedMemoryChunk> sorted = new ArrayList<>(allocatedChunks);
        sorted.sort((a, b) -> Integer.compare(a.getLowAddress(), b.getLowAddress()));
        
        // Check for hole at the beginning
        if (sorted.get(0).getLowAddress() > 0) {
            freeChunks.add(new FreeMemoryChunk(0, sorted.get(0).getLowAddress() - 1));
        }
        
        // Check for holes between allocated chunks
        for (int i = 0; i < sorted.size() - 1; i++) {
            int gapStart = sorted.get(i).getHighAddress() + 1;
            int gapEnd = sorted.get(i + 1).getLowAddress() - 1;
            if (gapStart <= gapEnd) {
                freeChunks.add(new FreeMemoryChunk(gapStart, gapEnd));
            }
        }
        
        // Check for hole at the end
        if (sorted.get(sorted.size() - 1).getHighAddress() < getSize() - 1) {
            freeChunks.add(new FreeMemoryChunk(sorted.get(sorted.size() - 1).getHighAddress() + 1, getSize() - 1));
        }
        
        return freeChunks;
    }

    @Override
    public List<AllocatedMemoryChunk> allocatedChunks() {
        /* TODO
            Replace this return statement with the list of the currently allocated processes in the memory in the form
            of AllocatedMemoryChunks. If the memory is empty, return an empty List.
         */
        return new ArrayList<>(allocatedChunks);
    }

    @Override
    public List<Integer> allocatedProcessIDs() {
        /* TODO
            Replace this return statement with the list of IDs of the currently allocated processes in the memory.
            If the memory is empty, return an empty List.
         */
        List<Integer> ids = new ArrayList<>();
        for (AllocatedMemoryChunk chunk : allocatedChunks) {
            ids.add(chunk.getProcess().getProcessId());
        }
        return ids;
    }

    /**
     * Allocates a process to memory at the specified low address.
     * @param process The process to allocate
     * @param lowAddress The starting address for allocation
     */
    public void allocateProcess(se.lnu.os.ht25.a2.provided.data.Process process, int lowAddress) {
        int highAddress = lowAddress + process.getSizeInMemory() - 1;
        allocatedChunks.add(new AllocatedMemoryChunk(lowAddress, highAddress, process));
    }

    /**
     * Deallocates a process from memory.
     * @param processId The ID of the process to deallocate
     */
    public void deallocateProcess(int processId) {
        allocatedChunks.removeIf(chunk -> chunk.getProcess().getProcessId() == processId);
    }

    /**
     * Compacts the memory by moving all allocated processes to the lowest addresses.
     */
    public void compact() {
        // Sort allocated chunks by their current low address
        List<AllocatedMemoryChunk> sorted = new ArrayList<>(allocatedChunks);
        sorted.sort((a, b) -> Integer.compare(a.getLowAddress(), b.getLowAddress()));
        
        // Clear and reallocate at consecutive addresses starting from 0
        allocatedChunks.clear();
        int currentAddress = 0;
        for (AllocatedMemoryChunk chunk : sorted) {
            allocatedChunks.add(new AllocatedMemoryChunk(currentAddress, currentAddress + chunk.getSize() - 1, chunk.getProcess()));
            currentAddress += chunk.getSize();
        }
    }

}
