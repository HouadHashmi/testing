import java.util.*;

public class TransactionalStack<T> {
    private final Stack<T> mainStack;
    private final Stack<Stack<T>> transactionStacks;
    
    public TransactionalStack() {
        this.mainStack = new Stack<>();
        this.transactionStacks = new Stack<>();
    }
    
    public void begin() {
        transactionStacks.push(new Stack<>());
    }
    
    public void commit() {
        if (!isInTransaction()) {
            throw new IllegalStateException("No active transaction to commit");
        }
        
        Stack<T> currentTransaction = transactionStacks.pop();
        
        if (!isInTransaction()) {
            // Last transaction - commit to main stack
            Stack<T> tempStack = new Stack<>();
            while (!currentTransaction.isEmpty()) {
                tempStack.push(currentTransaction.pop());
            }
            
            while (!tempStack.isEmpty()) {
                mainStack.push(tempStack.pop());
            }
        } else {
            // Nested transaction - merge into parent transaction
            Stack<T> parentTransaction = transactionStacks.peek();
            Stack<T> tempStack = new Stack<>();
            
            while (!currentTransaction.isEmpty()) {
                tempStack.push(currentTransaction.pop());
            }
            
            while (!tempStack.isEmpty()) {
                parentTransaction.push(tempStack.pop());
            }
        }
    }
    
    public void rollback() {
        if (!isInTransaction()) {
            throw new IllegalStateException("No active transaction to rollback");
        }
        
        transactionStacks.pop();
    }
    
    public void push(T item) {
        if (isInTransaction()) {
            transactionStacks.peek().push(item);
        } else {
            mainStack.push(item);
        }
    }
    
    public T pop() {
        if (isInTransaction()) {
            Stack<T> currentTransaction = transactionStacks.peek();
            if (!currentTransaction.isEmpty()) {
                return currentTransaction.pop();
            }
        }
        
        if (mainStack.isEmpty()) {
            throw new EmptyStackException();
        }
        
        return mainStack.pop();
    }
    
    public T peek() {
        if (isInTransaction()) {
            Stack<T> currentTransaction = transactionStacks.peek();
            if (!currentTransaction.isEmpty()) {
                return currentTransaction.peek();
            }
        }
        
        if (mainStack.isEmpty()) {
            throw new EmptyStackException();
        }
        
        return mainStack.peek();
    }
    
    public boolean isEmpty() {
        if (isInTransaction()) {
            Stack<T> currentTransaction = transactionStacks.peek();
            return currentTransaction.isEmpty() && mainStack.isEmpty();
        }
        
        return mainStack.isEmpty();
    }
    
    public int size() {
        int size = mainStack.size();
        
        if (isInTransaction()) {
            size += transactionStacks.peek().size();
        }
        
        return size;
    }
    
    public boolean isInTransaction() {
        return !transactionStacks.isEmpty();
    }
}