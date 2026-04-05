import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.Test;

import javax.crypto.SecretKey;
import javax.lang.model.type.ArrayType;
import java.sql.Array;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class test {
    public static void main(String[] args) {
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        String secret = Encoders.BASE64.encode(key.getEncoded());
    }
    @Test
    public void generateKey(){
        ArrayList<String> arrayList = new ArrayList<>();
        String s = new String("123");
        Integer i = 1;
        ArrayList<Object> objects = new ArrayList<>();
    }

    class Solution {
        public int largestRectangleArea(int[] heights) {
            int[] left = new int[heights.length];
            int[] right = new int[heights.length];
            ArrayDeque<Integer> deque = new ArrayDeque<>();
            for(int i = 0;i<=heights.length-1;i++){
                while(!deque.isEmpty()&&heights[deque.getLast()]>=heights[i]){
                    deque.removeLast();
                }
                left[i] = deque.isEmpty()?-1:deque.getLast();
                deque.addLast(i);
            }
            deque.clear();
            for(int i = heights.length-1;i>=0;i--){
                while(!deque.isEmpty()&&heights[deque.getLast()]>=heights[i]){
                    deque.removeLast();
                }
                right[i] = deque.isEmpty()?heights.length:deque.getLast();
                deque.addLast(i);
            }
            int max = 0;
            for(int i = 0;i<=heights.length-1;i++ ){
                max = Math.max(max,(right[i]-left[i]-1)*heights[i]);
            }
            return max;
        }
    }
}
