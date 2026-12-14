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

// Entity 클래스 : 값을 담아 두는 용도의 클래스
class OrderHistoryEntity {
    // private으로 막고 getter로만 읽게 해서 객체가 만들어진 뒤에는 값을 못 바꾸게 함 (캡슐화)
    private String history_type;
    private int quantity;
    private int amount;

    OrderHistoryEntity(String history_type, int quantity, int amount) {
        this.history_type = history_type; // this.변수는 멤버 변수, 그냥 변수는 매개변수. 이름이 같아서 this로 구분함
        this.quantity = quantity;
        this.amount = amount;
    }

    // getter 메소드 : return으로 값을 돌려주고, 돌려주는 값의 타입이 반환형과 같아야 함
    public String getHistoryType() { return this.history_type; }
    public int getQuantity() { return this.quantity; }
    public int getAmount() { return this.amount; }
}

// abstract class : 추상 클래스. new로 직접 객체를 만들 수 없고 상속용으로만 씀
// implements Orderable : 인터페이스를 구현한다는 뜻. 원래는 인터페이스 메소드를 전부 구현해야 함
// order()는 여기서 구현하지 않고 자식 클래스에게 넘기기 때문에 abstract를 붙여야 컴파일이 됨
abstract class Item implements Orderable {
    private String item_code; // private : 이 클래스 안에서만 접근 가능 (정보 은닉)
    private String item_name; // 자식 클래스에서도 직접 접근 못 하고 getter를 써야 함
    private int unit_price;

    // protected : 같은 패키지와 자식 클래스에서 접근 가능
    // 자식 클래스의 order()에서 값을 바꿔야 해서 private 대신 protected로 선언함
    protected int stock;
    protected int total_order_amount;
    protected int history_count;
    protected OrderHistoryEntity[] history; // 객체 배열 선언. 객체 자체가 아니라 객체의 참조값(주소)을 담음

    Item(String item_code, String item_name, int unit_price, int stock) {
        this.item_code = item_code;
        this.item_name = item_name;
        this.unit_price = unit_price;
        this.stock = stock;
        this.total_order_amount = 0;
        this.history_count = 0;
        this.history = new OrderHistoryEntity[100]; // new로 배열 생성. 칸 100개만 만들어지고 각 칸은 아직 null임
    }

    // getter : private 변수를 밖에서 읽기만 할 수 있게 public 메소드로 열어 줌
    public String getItemCode() { return this.item_code; }
    public String getItemName() { return this.item_name; }
    public int getUnitPrice() { return this.unit_price; }
    public int getStock() { return this.stock; }

    // abstract 메소드 : 몸체 없이 선언만 하고 세미콜론으로 끝냄
    // 자식 클래스가 반드시 오버라이딩해야 하고, 안 하면 컴파일 에러가 남
    public abstract String getCategory();

    // protected 메소드 : 자식 클래스에서 물려받아 호출할 수 있음
    protected void checkQuantity(int quantity) throws OrderException {
        if (quantity <= 0) { // <= 비교 연산자. 작거나 같으면 true
            // throw : 예외 객체를 new로 만들어서 직접 던짐. 던지는 순간 메소드가 바로 끝남
            throw new OrderException("수량은 1개 이상이어야 합니다!");
        }
        return;
    }

    protected void addHistory(String history_type, int quantity, int amount) throws OrderException {
        // 배열이름.length : 배열 칸 수를 나타내는 속성. 메소드가 아니라서 괄호를 안 붙임
        if (this.history_count >= this.history.length) {
            throw new OrderException("내역을 더 저장할 수 없습니다!");
        }
        // history_count++ : 후위 증가 연산자. 지금 값을 인덱스로 먼저 쓰고 나서 1 증가함
        this.history[this.history_count++] = new OrderHistoryEntity(history_type, quantity, amount);
        return;
    }

    // 일반 메소드도 자식 클래스에서 오버라이딩할 수 있음 (SupplyItem에서 오버라이딩함)
    public int calcOrderAmount(int quantity) {
        return quantity * this.unit_price; // * 곱셈 연산자
    }

    // @Override : 어노테이션. 부모나 인터페이스의 메소드를 다시 정의한다고 컴파일러에게 알려 줌
    // 메소드 이름이나 매개변수를 틀리게 쓰면 컴파일 에러를 내 줘서 실수를 잡을 수 있음
    // 인터페이스 메소드를 구현할 때는 public을 꼭 붙여야 함 (접근 범위를 좁힐 수 없음)
    @Override
    public void use(int quantity) throws OrderException {
        checkQuantity(quantity); // 여기서 예외가 나면 아래 줄은 실행되지 않고 호출한 곳으로 예외가 넘어감
        if (quantity > this.stock) {
            // + 연산자로 문자열과 변수 값을 이어 붙여서 메시지를 만듦
            throw new OrderException("재고가 부족합니다! (현재 재고 : " + this.stock + "개)");
        }
        addHistory("사용", quantity, 0);
        this.stock -= quantity; // -= 복합 대입 연산자. stock = stock - quantity 와 같음
        // printf : 형식 지정 출력. %s는 문자열, %d는 정수가 들어갈 자리, \n은 줄바꿈
        System.out.printf("-> %s %d개 사용 (남은 재고 : %d개)\n", this.item_name, quantity, this.stock);
        return;
    }

    @Override
    public void printItemInfo() {
        System.out.println("품목 코드 : " + this.item_code); // 같은 클래스 안이라 private 변수도 바로 쓸 수 있음
        System.out.println("품목명 : " + this.item_name);
        System.out.println("단가 : " + this.unit_price + "원");
        System.out.println("현재 재고 : " + this.stock + "개");
        return; // 반환형이 void라서 값 없이 return만 씀
    }

    @Override
    public void printOrderHistory() {
        System.out.println("발주/사용 내역 --------------------------------");
        if (this.history_count == 0) { // == 기본형 값이 같은지 비교
            System.out.println("내역이 없습니다.");
        }
        // for문 : (초기식; 조건식; 증감식). 조건식이 참인 동안 반복함
        for (int i = 0; i < this.history_count; i++) {
            // 배열 칸의 참조값을 변수 h에 복사함. h와 배열 칸은 같은 객체를 가리킴
            OrderHistoryEntity h = this.history[i];
            // if-else : 조건이 참이면 if 블록, 거짓이면 else 블록을 실행함
            if (h.getAmount() > 0) {
                System.out.printf("%d. [%s] %d개 / %d원\n", i + 1, h.getHistoryType(), h.getQuantity(), h.getAmount());
            } else {
                System.out.printf("%d. [%s] %d개\n", i + 1, h.getHistoryType(), h.getQuantity());
            }
        }
        System.out.println("총 발주 금액 : " + this.total_order_amount + "원");
        return;
    }
}

// extends Item : Item 클래스를 상속받음. 부모의 멤버 변수와 메소드를 물려받음
// 자바는 클래스를 하나만 상속받을 수 있음 (단일 상속)
class FrozenItem extends Item {
    private int freezer_capacity; // 자식 클래스만 가지는 고유 멤버 변수

    FrozenItem(String item_code, String item_name, int unit_price, int stock, int freezer_capacity) {
        super(item_code, item_name, unit_price, stock); // super(...) : 부모 생성자 호출. 생성자 첫 줄에만 쓸 수 있음
        this.freezer_capacity = freezer_capacity;
    }

    @Override
    public String getCategory() { // 부모의 abstract 메소드를 오버라이딩해서 몸체를 채움
        return "냉동 식재료";
    }

    @Override
    public void order(int quantity) throws OrderException {
        checkQuantity(quantity); // 부모에게 물려받은 protected 메소드라 이름만으로 호출함
        if (this.stock + quantity > this.freezer_capacity) {
            // 괄호로 뺄셈을 먼저 계산하고 나서 문자열과 이어 붙임
            throw new OrderException("냉동고 보관 한도를 넘습니다! (더 넣을 수 있는 양 : "
                + (this.freezer_capacity - this.stock) + "개)");
        }
        int amount = calcOrderAmount(quantity); // 지역 변수 : 메소드 안에서만 쓰고 메소드가 끝나면 사라짐
        addHistory("발주", quantity, amount);
        this.stock += quantity; // stock은 부모의 protected 변수라 자식에서 바로 접근 가능
        this.total_order_amount += amount; // += 복합 대입 연산자
        // item_name은 부모의 private 변수라 직접 못 쓰고 getter로 가져옴
        System.out.printf("-> [냉동] %s %d개 발주 완료 (%d원)\n", getItemName(), quantity, amount);
        return;
    }

    @Override
    public void printItemInfo() {
        System.out.println("냉동 식재료 정보 +++++++++++++++++++++++++");
        super.printItemInfo(); // super.메소드() : 오버라이딩해서 가려진 부모 클래스의 메소드를 호출함
        System.out.println("보관 방법 : 영하 18도 이하 냉동 보관");
        System.out.println("냉동고 보관 한도 : " + this.freezer_capacity + "개");
        System.out.println("남은 보관 공간 : " + (this.freezer_capacity - this.stock) + "개");
        return;
    }
}

class FreshItem extends Item {
    private int shelf_life;
    private int max_order;

    FreshItem(String item_code, String item_name, int unit_price, int stock, int shelf_life, int max_order) {
        super(item_code, item_name, unit_price, stock);
        this.shelf_life = shelf_life;
        this.max_order = max_order;
    }

    @Override
    public String getCategory() {
        return "신선 식재료";
    }

    @Override
    public void order(int quantity) throws OrderException { // 같은 order()지만 클래스마다 내용이 다름 (오버라이딩)
        checkQuantity(quantity);
        if (quantity > this.max_order) {
            throw new OrderException("신선 식재료는 한 번에 " + this.max_order + "개까지만 발주할 수 있습니다! (유통기한 "
                + this.shelf_life + "일)");
        }
        int amount = calcOrderAmount(quantity);
        addHistory("발주", quantity, amount);
        this.stock += quantity;
        this.total_order_amount += amount;
        System.out.printf("-> [신선] %s %d개 발주 완료 (%d원)\n", getItemName(), quantity, amount);
        return;
    }

    @Override
    public void printItemInfo() {
        System.out.println("신선 식재료 정보 +++++++++++++++++++++++++");
        super.printItemInfo();
        System.out.println("보관 방법 : 냉장 보관");
        System.out.println("유통기한 : " + this.shelf_life + "일");
        System.out.println("1회 최대 발주량 : " + this.max_order + "개");
        return;
    }
}

class SupplyItem extends Item {
    private int box_size;

    SupplyItem(String item_code, String item_name, int unit_price, int stock, int box_size) {
        super(item_code, item_name, unit_price, stock);
        this.box_size = box_size;
    }

    @Override
    public String getCategory() {
        return "소모품";
    }

    // 부모의 일반 메소드 calcOrderAmount()를 오버라이딩함
    // 매개변수 이름은 달라도 타입과 개수, 반환형이 같으면 오버라이딩이 됨
    @Override
    public int calcOrderAmount(int box_count) {
        return box_count * this.box_size * getUnitPrice();
    }

    @Override
    public void order(int box_count) throws OrderException {
        checkQuantity(box_count);
        int pieces = box_count * this.box_size;
        int amount = calcOrderAmount(box_count); // 이 객체에서 오버라이딩한 calcOrderAmount()가 호출됨
        addHistory("발주", pieces, amount);
        this.stock += pieces;
        this.total_order_amount += amount;
        System.out.printf("-> [소모품] %s %d박스(%d개) 발주 완료 (%d원)\n", getItemName(), box_count, pieces, amount);
        return;
    }

    @Override
    public void printItemInfo() {
        System.out.println("소모품 정보 +++++++++++++++++++++++++");
        super.printItemInfo();
        System.out.println("1박스 개수 : " + this.box_size + "개");
        // 정수 / 정수 는 몫만 남고, % 는 나머지를 구하는 연산자
        System.out.printf("박스로 환산한 재고 : %d박스 + %d개\n", this.stock / this.box_size, this.stock % this.box_size);
        return;
    }
}

class OrderManager {
    // 부모 타입(Item) 배열 선언과 생성을 한 줄에 함
    // 부모 타입 배열 칸에는 자식 객체(FrozenItem, FreshItem, SupplyItem)를 전부 넣을 수 있음 (다형성)
    private Item[] items = new Item[50];
    private int item_count = 0;
    private int budget;
    private Scanner sc = new Scanner(System.in); // System.in은 키보드 입력. new로 Scanner 객체를 만듦

    OrderManager(int budget) {
        this.budget = budget;
    }

    // throws OrderException : 여기서 예외를 처리하지 않고 호출한 쪽으로 넘김
    void addItem(Item item) throws OrderException {
        if (this.item_count >= this.items.length) {
            throw new OrderException("더 이상 품목을 등록할 수 없습니다!");
        }
        if (findItem(item.getItemCode()) != null) { // != 같지 않으면 true. 참조 변수가 null이 아닌지 검사할 때 씀
            throw new OrderException("이미 등록된 품목 코드입니다! (" + item.getItemCode() + ")");
        }
        this.items[this.item_count++] = item;
        return;
    }

    // 반환형이 Item인 메소드. 찾은 객체의 참조값을 돌려줌
    Item findItem(String item_code) {
        for (int i = 0; i < this.item_count; i++) {
            // 문자열은 == 대신 equals()로 비교해야 내용이 같은지 비교됨 (==는 주소 비교)
            if (this.items[i].getItemCode().equals(item_code)) {
                return this.items[i]; // return을 만나면 반복문 중간이어도 메소드가 바로 끝남
            }
        }
        return null; // null : 가리키는 객체가 없다는 뜻
    }

    Item findItemOrThrow(String item_code) throws OrderException {
        Item item = findItem(item_code);
        if (item == null) {
            throw new OrderException("없는 품목 코드입니다! (" + item_code + ")");
        }
        return item;
    }

    void run() {
        // while(true) : 조건이 항상 참이라 return을 만나기 전까지 계속 반복함
        while (true) {
            printMenu(); // 같은 클래스의 메소드는 이름만으로 호출할 수 있음
            // try 블록 : 예외가 날 수 있는 코드를 넣음. 예외가 나면 바로 맞는 catch 블록으로 넘어감
            try {
                int menu = this.sc.nextInt(); // nextInt() : 입력을 정수로 읽음
                // switch : 변수 값과 같은 case로 이동해서 실행함
                // break가 없으면 아래 case까지 이어서 실행돼서 case마다 break를 씀
                switch (menu) {
                    case 1:
                        registerItem();
                        break;
                    case 2:
                        searchItem();
                        break;
                    case 3:
                        orderItem();
                        break;
                    case 4:
                        useItem();
                        break;
                    case 5:
                        printAllStock();
                        break;
                    case 0:
                        System.out.println("발주 관리 프로그램을 종료합니다.");
                        return; // 메소드가 끝나면서 while문도 같이 빠져나감
                    default: // 어떤 case에도 해당하지 않으면 실행됨
                        System.out.println("-> 잘못된 메뉴 입력입니다!");
                }
            } catch (InputMismatchException e) { // catch (예외클래스 변수) : 그 타입의 예외가 났을 때만 실행됨
                System.out.println("-> 숫자를 입력해야 합니다!");
                this.sc.nextLine(); // 잘못된 입력이 버퍼에 남아 있어서 nextLine()으로 비워 줌. 안 비우면 같은 예외가 계속 반복됨
            } catch (OrderException e) { // catch를 여러 개 이어서 예외 종류별로 따로 처리할 수 있음
                System.out.println("-> " + e.getMessage()); // getMessage() : 예외를 만들 때 넣은 메시지를 꺼냄
            }
        }
    }

    void printMenu() {
        System.out.println("========== 맘스터치 발주 관리 ==========");
        System.out.println("1. 품목 등록");
        System.out.println("2. 품목 조회");
        System.out.println("3. 발주하기");
        System.out.println("4. 재고 사용");
        System.out.println("5. 전체 재고 현황");
        System.out.println("0. 종료");
        System.out.println("입력 >> ");
        return;
    }

    void registerItem() throws OrderException {
        System.out.println("품목등록!");
        System.out.println("0:냉동 식재료/1:신선 식재료/2:소모품");
        System.out.print("품목 선택 : "); // print는 줄을 안 바꿔서 같은 줄에 입력받음
        int type = this.sc.nextInt();
        // || 논리 OR 연산자. 둘 중 하나라도 참이면 참
        if (type < 0 || type > 2) {
            throw new OrderException("잘못된 품목 종류입니다!");
        }
        System.out.print("품목 코드 : ");
        String code = this.sc.next(); // next() : 공백 전까지 한 단어를 문자열로 읽음
        if (findItem(code) != null) {
            throw new OrderException("이미 등록된 품목 코드입니다! (" + code + ")");
        }
        System.out.print("품목명(띄어쓰기 없이) : ");
        String name = this.sc.next();
        System.out.print("단가 : ");
        int price = this.sc.nextInt();
        System.out.print("현재 재고 : ");
        int stock = this.sc.nextInt();
        if (price <= 0 || stock < 0) {
            throw new OrderException("단가는 1원 이상, 재고는 0개 이상이어야 합니다!");
        }

        Item item; // 부모 타입 참조 변수를 선언만 해 두고 아래에서 자식 객체를 넣음
        // if - else if - else : 위에서부터 조건을 검사해서 처음 참인 블록 하나만 실행함
        if (type == 0) {
            System.out.print("냉동고 보관 한도 : ");
            int capacity = this.sc.nextInt();
            if (capacity < stock) {
                throw new OrderException("보관 한도는 현재 재고보다 작을 수 없습니다!");
            }
            item = new FrozenItem(code, name, price, stock, capacity); // 자식 객체를 부모 타입 변수에 넣음 (업캐스팅)
        } else if (type == 1) {
            System.out.print("유통기한(일) : ");
            int life = this.sc.nextInt();
            System.out.print("1회 최대 발주량 : ");
            int max = this.sc.nextInt();
            // && 논리 AND 연산자. 둘 다 참이어야 참. 앞에 ! 를 붙여서 결과를 반대로 뒤집음
            if (!(life > 0 && max > 0)) {
                throw new OrderException("유통기한과 최대 발주량은 1 이상이어야 합니다!");
            }
            item = new FreshItem(code, name, price, stock, life, max);
        } else {
            System.out.print("1박스 개수 : ");
            int box = this.sc.nextInt();
            if (box <= 0) {
                throw new OrderException("1박스 개수는 1개 이상이어야 합니다!");
            }
            item = new SupplyItem(code, name, price, stock, box);
        }
        addItem(item);
        System.out.println("-> " + item.getCategory() + " [" + name + "] 등록이 완료 되었습니다!");
        return;
    }

    void searchItem() throws OrderException {
        System.out.println("품목조회!");
        System.out.print("조회할 품목 코드 : ");
        Item item = findItemOrThrow(this.sc.next()); // 메소드 호출 결과를 바로 다른 메소드의 인자로 넘김
        // item은 Item 타입 변수지만 실제 객체가 FrozenItem이면 FrozenItem의 printItemInfo()가 실행됨
        // 실행할 때 실제 객체를 보고 오버라이딩된 메소드를 고름 (동적 바인딩, 다형성)
        item.printItemInfo();
        System.out.println("##################################################");
        item.printOrderHistory(); // 자식에서 오버라이딩하지 않아서 부모 Item의 메소드가 실행됨
        return;
    }

    void orderItem() throws OrderException {
        System.out.println("발주하기!");
        System.out.println("남은 발주 예산 : " + this.budget + "원");
        System.out.print("발주할 품목 코드 : ");
        Item item = findItemOrThrow(this.sc.next());
        // instanceof : 참조 변수가 가리키는 실제 객체가 그 클래스 타입인지 검사해서 true/false를 돌려줌
        if (item instanceof SupplyItem) {
            System.out.print("발주 박스 수 : ");
        } else {
            System.out.print("발주 수량 : ");
        }
        int quantity = this.sc.nextInt();
        int amount = item.calcOrderAmount(quantity); // SupplyItem이면 오버라이딩된 계산 방법이 쓰임
        if (amount > this.budget) {
            throw new OrderException("발주 예산이 부족합니다! (필요 금액 : " + amount + "원, 남은 예산 : " + this.budget + "원)");
        }
        item.order(quantity); // 여기서 예외가 나면 아래 예산 차감 줄은 실행되지 않음
        this.budget -= amount;
        System.out.println("-> 남은 발주 예산 : " + this.budget + "원");
        return;
    }

    void useItem() throws OrderException {
        System.out.println("재고사용!");
        System.out.print("사용할 품목 코드 : ");
        Item item = findItemOrThrow(this.sc.next());
        System.out.print("사용 수량 : ");
        int quantity = this.sc.nextInt();
        item.use(quantity); // use()는 Orderable 인터페이스 메소드라 부모 타입 변수로도 호출할 수 있음
        return;
    }

    void printAllStock() {
        System.out.println("전체 재고 현황 --------------------------------");
        for (int i = 0; i < this.item_count; i++) {
            System.out.printf("[%s] %s (%s) 재고 : %d개\n", this.items[i].getItemCode(), this.items[i].getItemName(),
                this.items[i].getCategory(), this.items[i].getStock());
        }
        System.out.println("남은 발주 예산 : " + this.budget + "원");
        return;
    }
}

// public class 이름은 파일 이름(FinalCode.java)과 같아야 함
public class FinalCode {
    // main 메소드 : 프로그램 시작점. static이라 객체를 만들지 않아도 JVM이 바로 호출할 수 있음
    public static void main(String[] args) {
        OrderManager manager = new OrderManager(3000000); // 생성자에 이번 달 발주 예산을 넘김

        // try-catch : addItem()이 OrderException을 던질 수 있어서 main에서 잡아서 처리함
        try {
            // new로 만든 자식 객체를 Item 타입 매개변수로 넘김 (업캐스팅)
            manager.addItem(new FrozenItem("F001", "싸이버거 치킨패티", 1200, 80, 300));
            manager.addItem(new FrozenItem("F002", "케이준 감자튀김", 9000, 10, 40));
            manager.addItem(new FreshItem("V001", "양상추", 2500, 8, 3, 20));
            manager.addItem(new FreshItem("V002", "토마토", 800, 30, 5, 60));
            manager.addItem(new SupplyItem("S001", "버거 포장지", 30, 400, 500));
            manager.addItem(new SupplyItem("S002", "콜라 컵", 60, 300, 1000));
        } catch (OrderException e) {
            System.out.println("기본 품목 등록 실패 : " + e.getMessage());
        }

        manager.run(); // 참조변수.메소드() 로 객체의 메소드를 호출함
        return;
    }
}
