// 기말 프로젝트 : 맘스터치 매장 발주 관리 시스템
// Step1 ~ Step5 카드 시스템의 구조(인터페이스, 부모 클래스, 자식 클래스, Manager, Entity)를
// 패스트푸드 매장의 식재료, 소모품 발주 관리 주제로 바꿔서 작성함

import java.util.InputMismatchException; // 숫자를 읽어야 하는데 문자가 들어오면 Scanner가 던지는 예외 클래스
import java.util.Scanner; // import : 다른 패키지(java.util)의 클래스를 가져와서 이름만으로 쓸 수 있게 함

// 사용자 정의 예외 클래스
// extends Exception : 자바가 제공하는 Exception 클래스를 상속받아서 원하는 예외를 직접 만듦
// Exception을 상속받으면 checked 예외라서, 이 예외를 던지는 메소드에는 throws를 꼭 써야 함
class OrderException extends Exception {
    // 생성자 : 클래스 이름과 같고 반환형이 없음
    OrderException(String message) {
        super(message); // 부모(Exception) 생성자에 메시지를 넘김. 나중에 getMessage()로 꺼낼 수 있음
    }
}

// interface 키워드로 인터페이스 선언
// 메소드의 모양(반환형, 이름, 매개변수)만 정해 두고 몸체 {}는 쓰지 않음
// 인터페이스 메소드는 안 써도 자동으로 public abstract가 붙음
interface Orderable {
    // throws OrderException : 이 메소드가 실행 중에 OrderException을 던질 수 있다고 미리 선언함
    void order(int quantity) throws OrderException;
    void use(int quantity) throws OrderException;
    void printItemInfo();
    void printOrderHistory();
}

public class FinalCode {
    public static void main(String[] args) {
        // 작성 및 주석 작업...
        return;
    }
}
