import math


class HalsteadMetrics:
    def __init__(self, eta1=0, eta2=0, eta2_star=0, N1=0, N2=0):
        self.eta1 = eta1
        self.eta2 = eta2
        self.eta2_star = eta2_star
        self.N1 = N1
        self.N2 = N2

        # Вычислимые поля
        self.eta = 0
        self.N = 0
        self.N_star = 0.0
        self.V_star = 0.0
        self.V = 0.0
        self.L = 0.0
        self.L_hat = 0.0
        self.I = 0.0
        self.T1_star = 0.0
        self.T2_star = 0.0
        self.T3_star = 0.0

    def calculate(self, S=18.0):
        self.eta = self.eta1 + self.eta2
        self.N = self.N1 + self.N2

        def safe_log2(x):
            return math.log2(x) if x > 0 else 0.0

        self.N_star = (self.eta1 * safe_log2(self.eta1) +
                       self.eta2 * safe_log2(self.eta2))

        self.V_star = (2.0 + self.eta2_star) * safe_log2(2.0 + self.eta2_star)

        self.V = self.N * safe_log2(self.eta) if self.eta > 0 else 0.0

        self.L = (self.V_star / self.V) if self.V > 0 else 0.0

        if self.eta1 > 0 and self.N2 > 0:
            self.L_hat = (2.0 / self.eta1) * (self.eta2 / float(self.N2))
            self.I = ((2.0 / self.eta1) * (self.eta2 / float(self.N2)) *
                      (self.N1 + self.N2) * safe_log2(self.eta1 + self.eta2))
        else:
            self.L_hat = 0.0
            self.I = 0.0

        self.T1_star = (self.V * self.V) / (S * self.V_star) if (S > 0 and self.V_star > 0) else 0.0

        if self.eta2 > 0 and S > 0 and self.eta > 0:
            self.T2_star = (self.eta1 * self.N2 *
                            (self.eta1 * safe_log2(self.eta1) + self.eta2 * safe_log2(self.eta2)) *
                            safe_log2(self.eta)) / (2.0 * S * self.eta2)
            self.T3_star = (self.eta1 * self.N2 * self.N * safe_log2(self.eta)) / (2.0 * S * self.eta2)
        else:
            self.T2_star = 0.0
            self.T3_star = 0.0

    def print(self, algorithm_name):
        print(f"=== {algorithm_name} ===")
        print(f"η1 (операторы): {self.eta1}")
        print(f"η2 (операнды): {self.eta2}")
        print(f"η2* (вх/вых параметры): {self.eta2_star}")
        print(f"N1 (вхождения операторов): {self.N1}")
        print(f"N2 (вхождения операндов): {self.N2}")
        print(f"η (длина словаря): {self.eta}")
        print(f"N (длина реализации): {self.N}")
        print(f"N* (предсказанная длина): {self.N_star:.2f}")
        print(f"V* (потенциальный объем): {self.V_star:.2f}")
        print(f"V (объем реализации): {self.V:.2f}")
        print(f"L (уровень через V*): {self.L:.2f}")
        print(f"L^ (уровень по реализации): {self.L_hat:.2f}")
        print(f"I (интеллектуальное содержание): {self.I:.2f}")
        print(f"T1* (время через V*): {self.T1_star:.2f} сек")
        print(f"T2* (время через N*): {self.T2_star:.2f} сек")
        print(f"T3* (время через N): {self.T3_star:.2f} сек")
        print()


if __name__ == "__main__":
    print("Вычисление метрических характеристик реализаций алгоритмов")
    print("==========================================================")
    print()

    algorithms = []

    # 1. Минимальный элемент массива
    min_elem = HalsteadMetrics(eta1=6, eta2=5, eta2_star=3, N1=15, N2=20)
    min_elem.calculate()
    algorithms.append(min_elem)
    min_elem.print("1. Минимальный элемент массива")

    # 2. Сортировка пузырьком
    bubble_sort = HalsteadMetrics(eta1=7, eta2=6, eta2_star=2, N1=25, N2=35)
    bubble_sort.calculate()
    algorithms.append(bubble_sort)
    bubble_sort.print("2. Сортировка пузырьком")

    # 3. Бинарный поиск
    binary_search = HalsteadMetrics(eta1=8, eta2=6, eta2_star=3, N1=18, N2=25)
    binary_search.calculate()
    algorithms.append(binary_search)
    binary_search.print("3. Бинарный поиск")

    # 4. Минимальный элемент 2D массива
    min_2d = HalsteadMetrics(eta1=7, eta2=7, eta2_star=4, N1=22, N2=32)
    min_2d.calculate()
    algorithms.append(min_2d)
    min_2d.print("4. Минимальный элемент 2D массива")

    # 5. Обратный порядок массива
    reverse_array = HalsteadMetrics(eta1=5, eta2=5, eta2_star=2, N1=12, N2=18)
    reverse_array.calculate()
    algorithms.append(reverse_array)
    reverse_array.print("5. Обратный порядок массива")

    # 6. Циклический сдвиг влево
    cyclic_shift = HalsteadMetrics(eta1=6, eta2=6, eta2_star=3, N1=16, N2=24)
    cyclic_shift.calculate()
    algorithms.append(cyclic_shift)
    cyclic_shift.print("6. Циклический сдвиг влево")

    # 7. Замена всех вхождений
    replace_all = HalsteadMetrics(eta1=5, eta2=6, eta2_star=4, N1=14, N2=21)
    replace_all.calculate()
    algorithms.append(replace_all)
    replace_all.print("7. Замена всех вхождений")

    print("=== Средние значения уровней языков ===")
    sum_lambda1 = 0.0
    sum_lambda2 = 0.0

    for alg in algorithms:
        lambda1 = alg.L * alg.V
        lambda2 = (alg.V_star * alg.V_star) / alg.V if alg.V > 0 else 0.0
        sum_lambda1 += lambda1
        sum_lambda2 += lambda2

    n = len(algorithms) if algorithms else 1
    print(f"λ1 (средний): {sum_lambda1 / n:.2f}")
    print(f"λ2 (средний): {sum_lambda2 / n:.2f}")
