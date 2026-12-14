// 기말 과제 : Step5 카드 프로젝트에 Card를 상속받는 PointCard 클래스 추가

import java.util.Scanner; // import로 java.util 패키지의 Scanner 클래스를 가져옴. 이렇게 해야 Scanner라는 이름만으로 쓸 수 있음

// interface 키워드로 인터페이스 선언함
// 인터페이스에는 메소드의 모양(반환형, 이름, 매개변수)만 쓰고 몸체 {}는 안 씀
// 인터페이스 메소드는 안 써도 자동으로 public abstract가 붙음
interface Cardable {
    void payCard(String payment_title, int payment); // 선언만 하고 세미콜론으로 끝냄
    void payTrans(int fee);
    void printCardInfo();
    void printCardHistory();
}

// Entity 클래스 : 값을 담아 두는 용도의 클래스
class UseHistoryEntity {
    String use_history_str; // 멤버 변수(필드) 선언. 접근 제한자를 안 쓰면 default라서 같은 패키지 안에서만 접근 가능함
    int use_history_int;

    // 생성자 : 클래스 이름과 같고 반환형을 쓰지 않음. new로 객체를 만들 때 자동으로 호출됨
    UseHistoryEntity(String use_history_str, int use_history_int) {
        this.use_history_str = use_history_str; // this.변수는 멤버 변수, 그냥 변수는 매개변수. 이름이 같아서 this로 구분함
        this.use_history_int = use_history_int;
    }
}

// abstract class : 추상 클래스. new로 직접 객체를 만들 수 없고 상속용으로만 씀
// implements : 인터페이스를 구현한다는 키워드. 원래는 Cardable의 메소드를 전부 구현해야 함
// payCard는 여기서 구현하지 않고 자식 클래스가 구현하게 넘겨서 abstract를 붙여야 컴파일이 됨
abstract class Card implements Cardable {
    String card_nickname;
    private String card_number; // private : 이 클래스 안에서만 접근 가능함 (정보 은닉, 캡슐화)
    private String passwd;      // private라서 자식 클래스에서도 직접 접근 못함
    String owner;
    int total_amount_used;
    int payment_no;
    int total_trans_fee;

    UseHistoryEntity[] history; // 객체 배열 선언. UseHistoryEntity 객체의 참조값(주소)을 담는 배열임

    Card(String card_nickname, String card_number, String passwd, String owner) {
        this.card_nickname = card_nickname;
        this.card_number = card_number;
        this.passwd = passwd;
        this.owner = owner;
        this.total_amount_used = 0;
        this.payment_no = 0;
        this.total_trans_fee = 0;
        this.history = new UseHistoryEntity[100]; // new로 배열 생성. 칸 100개만 만들어지고 각 칸은 아직 null임
    }

    // getter 메소드 : private 변수를 밖에서 읽을 수 있게 public 메소드로 열어 줌
    // return으로 값을 돌려주고, 돌려주는 값의 타입이 반환형(String)과 같아야 함
    public String getCardNumber() { return this.card_number; }
    public String getPasswd() { return this.passwd; }

    // 인터페이스 메소드를 구현할 때는 public을 꼭 붙여야 함
    // 인터페이스 쪽이 public이라서 구현하는 쪽에서 접근 범위를 더 좁힐 수 없음
    public void printCardInfo() {
        System.out.println("카드 소유주 : " + this.owner); // + 연산자로 문자열과 변수 값을 이어 붙임
        System.out.println("카드 별칭 : " + this.card_nickname);
        System.out.println("카드 번호 : " + this.card_number); // 같은 클래스 안이라 private 변수도 바로 쓸 수 있음
        System.out.println("카드 비밀번호 : " + this.passwd);
        return; // 반환형이 void라서 값 없이 return만 씀
    }

    public void printCardHistory() {
        System.out.println("카드 정보 출력(내역) --------------------------------");
        // for문 : (초기식; 조건식; 증감식). 조건식이 참인 동안 반복함
        for (int i = 0; i < this.payment_no; i++) {
            // printf : 형식을 지정해서 출력함. %d는 정수, %s는 문자열이 들어갈 자리, \n은 줄바꿈
            // 배열[인덱스].변수 로 배열 칸에 들어 있는 객체의 멤버 변수에 접근함
            System.out.printf("사용 내역(%d번째) : [%s] [%d원]\n"
                , i + 1, this.history[i].use_history_str
                , this.history[i].use_history_int);
        }
        System.out.printf("교통카드 사용 금액(누적) : %d원\n", this.total_trans_fee);
        return;
    }

    public void payTrans(int fee) {
        this.total_trans_fee += fee; // += 복합 대입 연산자. total_trans_fee = total_trans_fee + fee 와 같음
        System.out.printf(" -> 교통카드 %d원 사용! (누적:%d원)\n", fee, this.total_trans_fee);
        return;
    }
}

// extends : Card 클래스를 상속받음. Card의 멤버 변수와 메소드를 물려받음
// 자바는 클래스 상속을 하나만 할 수 있음 (단일 상속)
class CreditCard extends Card {
    int limit_amount;
    int annual_fee;

    CreditCard(String card_nickname, String card_number, String passwd, String owner,
        int limit_amount, int annual_fee) {
        super(card_nickname, card_number, passwd, owner); // super(...) : 부모 클래스(Card)의 생성자를 호출함. 생성자 첫 줄에만 쓸 수 있음
        this.limit_amount = limit_amount;
        this.annual_fee = annual_fee;
    }

    // @Override : 어노테이션. 부모나 인터페이스의 메소드를 다시 정의한다고 컴파일러에게 알려 줌
    // 메소드 이름이나 매개변수를 잘못 쓰면 컴파일 에러를 내 줘서 실수를 잡을 수 있음
    @Override
    public void payCard(String payment_title, int payment) {
        // if-else : 조건식이 참이면 if 블록, 거짓이면 else 블록을 실행함
        if (this.total_amount_used + payment > this.limit_amount) {
            System.out.println("-> 한도 초과 입니다!");
        } else {
            this.total_amount_used += payment;
            // payment_no++ : 후위 증가 연산자. 지금 값을 인덱스로 먼저 쓰고 나서 1 증가함
            // new로 객체를 만들고 그 참조값을 배열 칸에 넣음
            this.history[payment_no++] = new UseHistoryEntity(payment_title, payment);
            System.out.printf("-> %s [%d원] - %d번 신용카드로 결제\n", payment_title, payment, payment_no);
        }
        return;
    }

    @Override
    public void printCardInfo() {
        System.out.println("신용카드 정보 출력 +++++++++++++++++++++++++");
        super.printCardInfo(); // super.메소드() : 오버라이딩해서 가려진 부모 클래스의 메소드를 호출함
        System.out.println("카드 결제 금액 한도 : " + limit_amount);
        // 정수 / 정수 는 몫만 남고 소수점 아래는 버려짐
        System.out.printf("카드 연회비/월연회비(A) : %d / %d\n", annual_fee, annual_fee / 12);
        System.out.println("카드 결제 대금(B) : " + total_amount_used);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("카드 총 결제 대금(A+B) : " + (annual_fee / 12 + total_amount_used)); // 괄호로 먼저 더한 다음 문자열과 이어 붙임
        return;
    }
}

class CheckCard extends Card {
    int deposit;

    CheckCard(String card_nickname, String card_number, String passwd, String owner, int deposit) {
        super(card_nickname, card_number, passwd, owner);
        this.deposit = deposit;
    }

    @Override
    public void payCard(String payment_title, int payment) {
        if (payment > deposit) { // > 비교 연산자. 결과는 true 또는 false
            System.out.println("-> 잔액 부족 입니다!");
        } else {
            this.total_amount_used += payment;
            deposit -= payment; // -= 복합 대입 연산자. deposit = deposit - payment 와 같음
            this.history[payment_no++] = new UseHistoryEntity(payment_title, payment);
            System.out.printf("-> %s [%d원] - %d번 체크카드로 결제\n", payment_title, payment, payment_no);
        }
        return;
    }

    @Override
    public void printCardInfo() {
        System.out.println("체크카드 정보 출력 +++++++++++++++++++++++++");
        super.printCardInfo();
        System.out.println("카드 잔액(예금액) : " + deposit);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("카드 총 결제한 금액 : " + total_amount_used);
        System.out.println("남은 예금액: " + deposit);
        return;
    }
}

// 기말 과제로 새로 추가한 클래스
// extends Card로 Card를 상속받아서 카드 공통 변수와 메소드를 그대로 물려받음
class PointCard extends Card {
    int point; // PointCard만 가지는 고유 멤버 변수

    // 생성자. 매개변수 5개 중 4개는 부모 생성자로 넘기고 p만 여기서 저장함
    PointCard(String nickname, String cardnumber, String pwd, String own, int p) {
        super(nickname, cardnumber, pwd, own); // 부모 생성자 호출이 생성자 첫 줄에 와야 함
        this.point = p; // 매개변수 이름이 p라서 this 없이 point = p 로 써도 되지만 멤버 변수라는 걸 보이려고 this를 붙임
    }

    @Override
    public void payCard(String payment_title, int payment) { // 오버라이딩. 부모 쪽과 반환형, 이름, 매개변수가 똑같아야 함
        if (payment > this.point) {
            System.out.println("-> 포인트 부족 입니다!");
        } else {
            this.total_amount_used += payment; // total_amount_used는 부모 Card에 선언된 변수지만 상속받아서 this로 바로 씀
            this.point -= payment;
            this.history[payment_no++] = new UseHistoryEntity(payment_title, payment);
            System.out.printf("-> %s [%d원] - %d번 포인트 카드로 결제\n", payment_title, payment, payment_no);
        }
        return;
    }

    @Override
    public void printCardInfo() { // 오버라이딩
        System.out.println("포인트카드 정보 출력 +++++++++++++++++++++++++");
        super.printCardInfo(); // 공통 정보 출력은 부모 메소드를 그대로 재사용함
        System.out.println("카드 잔액(잔여 포인트) : " + this.point);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("카드 총 결제한 금액 : " + this.total_amount_used);
        System.out.println("남은 포인트 : " + this.point);
        return;
    }
}

class CardManager {
    // 부모 타입(Card) 배열 선언과 생성을 한 줄에 함
    // 부모 타입 배열 칸에는 자식 객체(CreditCard, CheckCard, PointCard)를 전부 넣을 수 있음 (다형성)
    private Card[] cards = new Card[100];
    private int card_count = 0;
    private Scanner sc = new Scanner(System.in); // System.in은 키보드 입력. new로 Scanner 객체를 만듦

    void run() {
        // while(true) : 조건이 항상 참이라 return이나 break를 만나기 전까지 계속 반복함
        while (true) {
            printMenu(); // 같은 클래스 안의 메소드는 이름만으로 호출할 수 있음
            int menu = sc.nextInt(); // nextInt() : 입력을 정수(int)로 읽음

            // switch : 변수 값과 같은 case로 이동해서 실행함
            // break가 없으면 아래 case까지 이어서 실행되기 때문에 case마다 break를 씀
            switch (menu) {
                case 1:
                    createCard();
                    break;
                case 2:
                    searchCard();
                    break;
                case 3:
                    useCard();
                    break;
                case 4:
                    useTrans();
                    break;
                case 0:
                    System.out.println("프로그램을 종료합니다.");
                    return; // return으로 메소드를 끝내면 while문도 같이 빠져나감
                default: // 어떤 case에도 해당하지 않을 때 실행됨
                    System.out.println("잘못된 메뉴 입력입니다.");
            }
        }
    }

    void printMenu() {
        System.out.println("1. 카드 생성");
        System.out.println("2. 카드 조회");
        System.out.println("3. 카드 사용");
        System.out.println("4. 교통카드 사용");
        System.out.println("0. 종료");
        System.out.println("입력 >> "); // println은 출력 후 줄을 바꿈
        return;
    }

    void createCard() {
        System.out.println("카드생성!");
        // 배열이름.length : 배열의 길이(칸 수)를 나타내는 속성. 메소드가 아니라서 괄호를 안 붙임
        if (card_count >= cards.length) {
            System.out.println("-> 더 이상 카드를 만들 수 없습니다!");
            return;
        }
        System.out.println("0:신용카드/1:체크카드/2:포인트카드");
        System.out.print("카드 선택 : "); // print는 줄을 안 바꾸고 출력해서 같은 줄에 입력받음
        int type = sc.nextInt();
        // || 는 논리 OR 연산자. 둘 중 하나라도 참이면 참
        if (type < 0 || type > 2) {
            System.out.println("-> 잘못된 카드 종류입니다!");
            return;
        }

        System.out.print("카드 이름 : ");
        String nickname = sc.next(); // next() : 공백 전까지 한 단어를 문자열로 읽음
        System.out.print("카드 번호 : ");
        String number = sc.next();
        System.out.print("카드 주인 : ");
        String owner = sc.next();
        System.out.print("카드 암호 : ");
        String passwd = sc.next();

        // == : 기본형(int) 값이 같은지 비교하는 연산자
        // if - else if - else : 위에서부터 차례로 조건을 검사해서 처음 참인 블록 하나만 실행함
        if (type == 0) {
            System.out.print("카드 한도 : ");
            int limit = sc.nextInt();
            System.out.print("연회비 : ");
            int fee = sc.nextInt();
            // 자식 객체를 부모 타입 배열 칸에 넣음 -> 자동 형변환(업캐스팅)
            cards[card_count++] = new CreditCard(nickname, number, passwd, owner, limit, fee);
            System.out.println("-> 신용 카드 생성이 완료 되었습니다!");
        } else if (type == 1) {
            System.out.print("예금액 : ");
            int deposit = sc.nextInt();
            cards[card_count++] = new CheckCard(nickname, number, passwd, owner, deposit);
            System.out.println("-> 체크 카드 생성이 완료 되었습니다!");
        } else {
            System.out.print("잔여 포인트 : ");
            int point = sc.nextInt();
            cards[card_count++] = new PointCard(nickname, number, passwd, owner, point);
            System.out.println("-> 포인트 카드 생성이 완료 되었습니다!");
        }
        return;
    }

    // 반환형이 Card인 메소드. 찾은 카드 객체의 참조값을 돌려줌
    Card findCard(String number) {
        for (int i = 0; i < card_count; i++) {
            // card_number는 private라서 직접 못 꺼내고 getter 메소드로 가져옴
            // 문자열은 == 대신 equals()로 비교해야 내용이 같은지 비교됨 (==는 주소 비교)
            if (cards[i].getCardNumber().equals(number)) {
                return cards[i]; // return을 만나면 반복 중이어도 바로 메소드가 끝남
            }
        }
        return null; // null : 가리키는 객체가 없다는 뜻
    }

    void searchCard() {
        System.out.println("카드조회!");
        System.out.print("조회할 카드 번호 : ");
        String number = sc.next();
        Card card = findCard(number); // 부모 타입 참조 변수로 받음
        if (card == null) { // 참조 변수가 null인지는 == 로 비교함
            System.out.println("-> 없는 카드 번호입니다!");
            return;
        }
        // card는 Card 타입 변수지만 실제 객체가 PointCard면 PointCard의 printCardInfo()가 실행됨
        // 실행할 때 실제 객체를 보고 오버라이딩된 메소드를 고름 (동적 바인딩, 다형성)
        card.printCardInfo();
        System.out.println("##################################################");
        card.printCardHistory(); // 자식 클래스에서 오버라이딩하지 않았으니 부모 Card의 메소드가 실행됨
        return;
    }

    void useCard() {
        System.out.println("카드사용!");
        System.out.print("결제 아이템 입력 : ");
        String title = sc.next();
        System.out.print("결제 금액 입력 : ");
        int payment = sc.nextInt();
        System.out.print("결제 카드 번호 입력 : ");
        String number = sc.next();
        Card card = findCard(number);
        if (card == null) {
            System.out.println("-> 없는 카드 번호입니다!");
            return;
        }
        // payCard는 Cardable 인터페이스에 선언되어 있어서 Card 타입 변수로도 호출할 수 있음
        card.payCard(title, payment);
        return;
    }

    void useTrans() {
        System.out.println("교통카드사용!");
        System.out.print("결제 카드 번호 입력 : ");
        String number = sc.next();
        Card card = findCard(number);
        if (card == null) {
            System.out.println("-> 없는 카드 번호입니다!");
            return;
        }
        System.out.print("교통 요금 입력 : ");
        int fee = sc.nextInt();
        card.payTrans(fee);
        return;
    }
}

// public class 이름은 파일 이름(CardProjectNow.java)과 같아야 함
public class CardProjectNow {
    // main 메소드 : 프로그램이 시작되는 곳
    // static이라서 객체를 만들지 않아도 JVM이 바로 호출할 수 있음
    public static void main(String[] args) {
        CardManager manager = new CardManager(); // 클래스이름 변수이름 = new 생성자(); 형태로 객체 생성
        manager.run(); // 참조변수.메소드() 로 객체의 메소드를 호출함
        return;
    }
}
