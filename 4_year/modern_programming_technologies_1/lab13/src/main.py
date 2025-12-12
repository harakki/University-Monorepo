import math


class HalsteadMetrics:
    def __init__(self, eta1=0, eta2=0, eta2_star=0, N1=0, N2=0):
        self.eta1 = eta1
        self.eta2 = eta2
        self.eta2_star = eta2_star
        self.N1 = N1
        self.N2 = N2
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
        if self.eta1 <= 0:
            self.eta1 = 1
        if self.eta2 <= 0:
            self.eta2 = 1
        if self.N2 <= 0:
            self.N2 = 1

        self.eta = self.eta1 + self.eta2
        self.N = self.N1 + self.N2

        self.N_star = self.eta1 * math.log2(self.eta1) + self.eta2 * math.log2(self.eta2)
        self.V_star = (2.0 + self.eta2_star) * math.log2(2.0 + self.eta2_star)
        self.V = self.N * math.log2(self.eta)
        self.L = self.V_star / self.V
        self.L_hat = (2.0 / self.eta1) * (self.eta2 / self.N2)
        self.I = (2.0 / self.eta1) * (self.eta2 / self.N2) * self.N * math.log2(self.eta)
        self.T1_star = (self.V * self.V) / (S * self.V_star)
        self.T2_star = (self.eta1 * self.N2 * (
                    self.eta1 * math.log2(self.eta1) + self.eta2 * math.log2(self.eta2)) * math.log2(self.eta)) / (
                                   2.0 * S * self.eta2)
        self.T3_star = (self.eta1 * self.N2 * self.N * math.log2(self.eta)) / (2.0 * S * self.eta2)

    def print(self, name):
        print(f"=== {name} ===")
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


def main():
    print("Вычисление метрических характеристик реализаций алгоритмов (lab13)")
    print("==============================================================\n")

    algorithms = []

    min_elem = HalsteadMetrics(eta1=6, eta2=6, eta2_star=3, N1=16, N2=22)
    min_elem.calculate()
    algorithms.append(min_elem)
    min_elem.print("1. Минимальный элемент массива")

    bubble_sort = HalsteadMetrics(eta1=8, eta2=7, eta2_star=2, N1=30, N2=40)
    bubble_sort.calculate()
    algorithms.append(bubble_sort)
    bubble_sort.print("2. Сортировка пузырьком")

    binary_search = HalsteadMetrics(eta1=8, eta2=6, eta2_star=3, N1=20, N2=28)
    binary_search.calculate()
    algorithms.append(binary_search)
    binary_search.print("3. Бинарный поиск")

    min_2d = HalsteadMetrics(eta1=8, eta2=8, eta2_star=4, N1=26, N2=36)
    min_2d.calculate()
    algorithms.append(min_2d)
    min_2d.print("4. Минимальный элемент 2D массива")

    reverse_array = HalsteadMetrics(eta1=6, eta2=6, eta2_star=2, N1=14, N2=20)
    reverse_array.calculate()
    algorithms.append(reverse_array)
    reverse_array.print("5. Обратный порядок массива")

    cyclic_shift = HalsteadMetrics(eta1=7, eta2=7, eta2_star=3, N1=18, N2=26)
    cyclic_shift.calculate()
    algorithms.append(cyclic_shift)
    cyclic_shift.print("6. Циклический сдвиг влево")

    replace_all = HalsteadMetrics(eta1=6, eta2=6, eta2_star=4, N1=18, N2=26)
    replace_all.calculate()
    algorithms.append(replace_all)
    replace_all.print("7. Замена всех вхождений")

    print("=== Средние значения уровней языков ===")
    sum_lambda1 = 0.0
    sum_lambda2 = 0.0

    for alg in algorithms:
        lambda1 = alg.L * alg.V
        lambda2 = (alg.V_star * alg.V_star) / alg.V if alg.V != 0 else 0.0
        sum_lambda1 += lambda1
        sum_lambda2 += lambda2

    print(f"λ1 (средний): {(sum_lambda1 / len(algorithms)):.2f}")
    print(f"λ2 (средний): {(sum_lambda2 / len(algorithms)):.2f}")

    print()
    print("=== Расчёт метрических характеристик ПС ===")

    def calc_for_eta2star(eta2s, n=5, v=20):
        print(f"\n-- η2* = {int(eta2s)} --")

        k = eta2s / 8.0
        print(f"k (прибл.) = η2*/8 = {k}")

        i = 1
        if k > 8.0:
            i = int(math.floor(math.log(eta2s) / 3.0)) + 1
        print(f"число уровней иерархии i = {i}")

        # Количество модулей на каждом уровне
        print("Модули по уровням (прибл.):")
        denom_print = 1.0
        for lvl in range(0, i):
            if lvl == 0:
                print(f"  Уровень {lvl+1}: 1")
                denom_print *= 8.0
                continue
            modules = eta2s / denom_print
            print(f"  Уровень {lvl+1}: {modules}")
            denom_print *= 8.0

        K = 1.0
        denom = 8.0
        for lvl in range(1, i):
            K += eta2s / denom
            denom *= 8.0
        print(f"K (общее число модулей) ≈ {K:.2f}")

        eta_2k = eta2s * math.log2(eta2s)
        N_k = 2.0 * eta_2k * math.log2(max(1.0, eta_2k))
        N_total = K * N_k
        print(f"N_k (длина модуля) ≈ {N_k}, N (длина ПС) ≈ {N_total}")

        V_total = K * N_k * math.log2(max(2.0, 2.0 * eta_2k))
        print(f"V (объем ПС) ≈ {V_total}")

        P = 3.0 / 8.0 * N_total
        print(f"P (команды ассемблера) ≈ {P}")

        T_k = P / (float(n) * float(v))
        print(f"T_k (календарное время, дней) при n={n}, v={v} => {T_k}")

        B0 = V_total / 3000.0
        print(f"B0 (начальное число ошибок) ≈ {B0}")

        tau = 0.5 * T_k
        t_n = float('nan')
        if B0 > 1.0:
            lnB0 = math.log(B0)
            t_n = (tau / lnB0) * 0.5 * T_k
            print(f"t_n (надежность) ≈ {t_n}\n")
        else:
            print("t_n (надежность): невозможно вычислить — B0 <= 1 (ln(B0) <= 0)")

        return (K, N_total, V_total, P, T_k, B0, tau, t_n)

    for e in [300, 400, 512]:
        calc_for_eta2star(float(e), 5, 20)


if __name__ == '__main__':
    main()
