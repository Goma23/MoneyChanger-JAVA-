import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MoneyChangerFrame extends JFrame {
    public MoneyChangerFrame() {
        setTitle("Money Changer - 박정찬 22011713");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new MyPanel());

        setSize(340, 330);
        setVisible(true);
    }

    class MyPanel extends JPanel {
        // 환산할 돈의 종류
        private int[] unit = {50000, 10000, 1000, 500, 100, 50, 10, 1};
        // 환산할 돈의 이름. 레이블로 출력됨
        private String[] text = {"오만원", "만원", "천원", "500원", "100원", "50원", "10원", "1원"};
        private JTextField source; // 사용자로부터 금액이 입력될 텍스트 필드
        private JTextField[] tf = new JTextField[8]; // 환산된 돈의 개수가 출력될 칸

        // [추가 기능] 사용할 화폐를 고르는 체크박스와 결과 요약 레이블
        private JCheckBox[] check = new JCheckBox[8];
        private JLabel summary;

        public MyPanel() {
            setBackground(Color.YELLOW); // 패널의 배경색 설정 (노란색 혹은 각자 원하는 색)
            setLayout(null);             // 패널의 배치관리자 제거

            // 금액 레이블
            JLabel la = new JLabel("금액");
            la.setHorizontalAlignment(JLabel.RIGHT);
            la.setSize(50, 20);
            la.setLocation(20, 20);
            add(la); // 레이블 la를 패널에 추가하기

            // 금액을 입력하는 JTextField
            source = new JTextField(30);
            source.setSize(100, 20);
            source.setLocation(100, 20);
            add(source);

            // 계산 버튼
            JButton calcBtn = new JButton("계산");
            calcBtn.setSize(70, 20);
            calcBtn.setLocation(210, 20);
            add(calcBtn);

            // [추가 기능] 체크박스가 바뀌면 바로 다시 계산하는 리스너 (모든 체크박스가 공유)
            ItemListener recalc = new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    if (source.getText().trim().length() > 0) // 입력된 금액이 있을 때만
                        calculate();
                }
            };

            // 계산된 액수별 돈의 갯수
            for (int i = 0; i < text.length; i++) {
                // [추가 기능] 화폐마다 사용 여부를 고르는 체크박스 (처음에는 모두 선택)
                check[i] = new JCheckBox("", true);
                check[i].setOpaque(false); // 패널의 노란 배경이 비치도록 투명하게
                check[i].setSize(20, 20);
                check[i].setLocation(25, 50 + i * 20);
                check[i].addItemListener(recalc);
                add(check[i]);

                la = new JLabel(text[i]);
                la.setHorizontalAlignment(JLabel.RIGHT);
                la.setSize(50, 20);
                la.setLocation(50, 50 + i * 20);
                add(la);
                tf[i] = new JTextField(30);
                tf[i].setHorizontalAlignment(JTextField.CENTER);
                tf[i].setSize(70, 20);
                tf[i].setLocation(120, 50 + i * 20);
                tf[i].setEditable(false); // 결과 칸은 사용자가 고칠 수 없게
                add(tf[i]);
            }

            // [추가 기능] 총 개수, 검산, 남은 금액을 보여 줄 요약 레이블
            summary = new JLabel("<html>금액을 입력하고 계산을 누르세요.<br>"
                    + "체크를 끄면 그 화폐는 빼고 계산합니다.</html>");
            summary.setVerticalAlignment(JLabel.TOP);
            summary.setSize(290, 60);
            summary.setLocation(20, 220);
            add(summary);

            // 계산 버튼의 Action 리스너
            ActionListener calcListener = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    calculate();
                }
            };
            calcBtn.addActionListener(calcListener);
            source.addActionListener(calcListener); // [추가 기능] 금액 입력 후 Enter 키로도 계산
        }

        // 입력된 금액을 선택된 화폐로 가장 큰 액수부터 나눈다.
        private void calculate() {
            String str = source.getText(); // source에 입력된 금액 문자열 가지고 오기
            str = str.trim().replace(",", ""); // [추가 기능] 앞뒤 공백과 "65,381"의 쉼표 제거
            if (str.length() == 0) return; // 입력된 금액이 없음

            int money;
            try {
                money = Integer.parseInt(str); // 입력된 금액 문자열 str을 정수로 변환
            } catch (NumberFormatException ex) { // [추가 기능] 숫자가 아니거나 너무 큰 수
                showError("0 이상의 정수만 입력하세요. (최대 2,147,483,647원)");
                return;
            }
            if (money < 0) {
                showError("음수 금액은 바꿀 수 없습니다.");
                return;
            }

            int original = money; // 검산을 위해 처음 금액 기억
            int total = 0;        // 총 화폐 개수
            int checkSum = 0;     // 나눈 결과를 다시 더한 금액
            int res;
            for (int i = 0; i < unit.length; i++) {
                if (!check[i].isSelected()) { // [추가 기능] 체크가 꺼진 화폐는 건너뜀
                    tf[i].setText("-");
                    continue;
                }
                res = money / unit[i]; // unit[i]의 개수 계산
                tf[i].setText(Integer.toString(res)); // 정수 res를 문자열로 바꾸기
                if (res > 0)
                    money = money % unit[i]; // money 갱신
                total += res;
                checkSum += res * unit[i];
            }

            // [추가 기능] 결과 요약: 총 개수, 검산, 바꾸지 못한 금액
            String line1 = "총 " + String.format("%,d", total) + "개  |  검산 "
                    + String.format("%,d", checkSum) + "원";
            String line2;
            if (money == 0)
                line2 = "<font color='#006400'>" + String.format("%,d", original)
                        + "원을 모두 바꿨습니다.</font>";
            else
                line2 = "<font color='#B00000'>남은 " + String.format("%,d", money)
                        + "원은 선택한 화폐로 바꿀 수 없습니다.</font>";
            summary.setText("<html>" + line1 + "<br>" + line2 + "</html>");
        }

        // [추가 기능] 잘못된 입력일 때 결과 칸을 비우고 빨간 글씨로 안내한다.
        private void showError(String message) {
            for (int i = 0; i < tf.length; i++)
                tf[i].setText("");
            summary.setText("<html><font color='#B00000'>" + message + "</font></html>");
        }
    }

    public static void main(String[] args) {
        new MoneyChangerFrame();
    }
}
