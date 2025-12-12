#include <iostream>
#include <vector>
#include <cmath>
#include <iomanip>

using std::cout; using std::endl;

// Метрики Холстеда
struct HalsteadMetrics
{
    int eta1{0}; // Число отдельных операторов
    int eta2{0}; // Число отдельных операндов
    int eta2_star{0}; // η2* - число единых по смыслу входных и выходных параметров
    int N1{0}; // Общее число вхождений операторов
    int N2{0}; // Общее число вхождений операндов
    int eta{0}; // Длина словаря
    int N{0}; // Длина реализации
    double N_star{0.0}; // Предсказанная длина по Холстеду
    double V_star{0.0}; // Потенциальный объем
    double V{0.0}; // Объем реализации
    double L{0.0}; // Уровень программы через потенциальный объем
    double L_hat{0.0}; // Уровень программы по реализации
    double I{0.0}; // Интеллектуальное содержание
    double T1_star{0.0}; // Прогнозируемое время через потенциальный объем
    double T2_star{0.0}; // Прогнозируемое время через длину по Холстеду
    double T3_star{0.0}; // Прогнозируемое время через метрические характеристики

    void calculate(double S = 18.0)
    {
        // Защита от деления на ноль и логарифма от `<= 0`
        if (eta1 <= 0) eta1 = 1;
        if (eta2 <= 0) eta2 = 1;
        if (N2 <= 0) N2 = 1;

        eta = eta1 + eta2;
        N = N1 + N2;

        N_star = eta1 * std::log2(static_cast<double>(eta1)) + eta2 * std::log2(static_cast<double>(eta2));
        V_star = (2.0 + static_cast<double>(eta2_star)) * std::log2(2.0 + static_cast<double>(eta2_star));
        V = static_cast<double>(N) * std::log2(static_cast<double>(eta));
        L = V_star / V;
        L_hat = (2.0 / static_cast<double>(eta1)) * (static_cast<double>(eta2) / static_cast<double>(N2));
        I = (2.0 / static_cast<double>(eta1)) * (static_cast<double>(eta2) / static_cast<double>(N2)) * static_cast<double>(N) * std::log2(static_cast<double>(eta));
        T1_star = (V * V) / (S * V_star);
        T2_star = (static_cast<double>(eta1) * static_cast<double>(N2) * N_star * std::log2(static_cast<double>(eta))) / (2.0 * S * static_cast<double>(eta2));
        T3_star = (static_cast<double>(eta1) * static_cast<double>(N2) * static_cast<double>(N) * std::log2(static_cast<double>(eta))) / (2.0 * S * static_cast<double>(eta2));
    }

    void print(const std::string& algorithm_name) const
    {
        cout << "=== " << algorithm_name << " ===" << endl;
        cout << "η1 (операторы): " << eta1 << endl;
        cout << "η2 (операнды): " << eta2 << endl;
        cout << "η2* (вх/вых параметры): " << eta2_star << endl;
        cout << "N1 (вхождения операторов): " << N1 << endl;
        cout << "N2 (вхождения операндов): " << N2 << endl;
        cout << "η (длина словаря): " << eta << endl;
        cout << "N (длина реализации): " << N << endl;
        cout << std::fixed << std::setprecision(2);
        cout << "N* (предсказанная длина): " << N_star << endl;
        cout << "V* (потенциальный объем): " << V_star << endl;
        cout << "V (объем реализации): " << V << endl;
        cout << "L (уровень через V*): " << L << endl;
        cout << "L^ (уровень по реализации): " << L_hat << endl;
        cout << "I (интеллектуальное содержание): " << I << endl;
        cout << "T1* (время через V*): " << T1_star << " сек" << endl;
        cout << "T2* (время через N*): " << T2_star << " сек" << endl;
        cout << "T3* (время через N): " << T3_star << " сек" << endl;
        cout << endl;
    }
};

int main()
{
    cout << "Вычисление метрических характеристик реализаций алгоритмов (lab13)" << endl;
    cout << "==============================================================" << endl << endl;

    std::vector<HalsteadMetrics> algorithms;

    HalsteadMetrics min_elem;
    min_elem.eta1 = 6; // =, <, [], for, return, if
    min_elem.eta2 = 6; // arr, n, i, min, min_idx, 0
    min_elem.eta2_star = 3; // arr, n, min_idx
    min_elem.N1 = 16;
    min_elem.N2 = 22;
    min_elem.calculate();
    algorithms.push_back(min_elem);
    min_elem.print("1. Минимальный элемент массива");

    HalsteadMetrics bubble_sort;
    bubble_sort.eta1 = 8; // =, <, [], for, if, swap, --, {}
    bubble_sort.eta2 = 7; // arr, n, i, j, temp, swapped, 0
    bubble_sort.eta2_star = 2; // arr, n
    bubble_sort.N1 = 30;
    bubble_sort.N2 = 40;
    bubble_sort.calculate();
    algorithms.push_back(bubble_sort);
    bubble_sort.print("2. Сортировка пузырьком");

    HalsteadMetrics binary_search;
    binary_search.eta1 = 8; // =, <, >, [], while, if, return, /
    binary_search.eta2 = 6; // arr, n, target, left, right, mid
    binary_search.eta2_star = 3; // arr, n, target
    binary_search.N1 = 20;
    binary_search.N2 = 28;
    binary_search.calculate();
    algorithms.push_back(binary_search);
    binary_search.print("3. Бинарный поиск");

    HalsteadMetrics min_2d;
    min_2d.eta1 = 8; // =, <, [], for, return, if, ++, {}
    min_2d.eta2 = 8; // arr, rows, cols, i, j, min, min_i, min_j
    min_2d.eta2_star = 4; // arr, rows, cols, min_i/min_j
    min_2d.N1 = 26;
    min_2d.N2 = 36;
    min_2d.calculate();
    algorithms.push_back(min_2d);
    min_2d.print("4. Минимальный элемент 2D массива");

    HalsteadMetrics reverse_array;
    reverse_array.eta1 = 6; // =, <, [], for, swap, --
    reverse_array.eta2 = 6; // arr, n, i, temp, 0, mid
    reverse_array.eta2_star = 2; // arr, n
    reverse_array.N1 = 14;
    reverse_array.N2 = 20;
    reverse_array.calculate();
    algorithms.push_back(reverse_array);
    reverse_array.print("5. Обратный порядок массива");

    HalsteadMetrics cyclic_shift;
    cyclic_shift.eta1 = 7; // =, <, [], for, %, -, {}
    cyclic_shift.eta2 = 7; // arr, n, shift, i, temp, 0, len
    cyclic_shift.eta2_star = 3; // arr, n, shift
    cyclic_shift.N1 = 18;
    cyclic_shift.N2 = 26;
    cyclic_shift.calculate();
    algorithms.push_back(cyclic_shift);
    cyclic_shift.print("6. Циклический сдвиг влево");

    HalsteadMetrics replace_all;
    replace_all.eta1 = 6; // =, ==, [], for, if, {}
    replace_all.eta2 = 6; // arr, n, old_val, new_val, i, count
    replace_all.eta2_star = 4; // arr, n, old_val, new_val
    replace_all.N1 = 18;
    replace_all.N2 = 26;
    replace_all.calculate();
    algorithms.push_back(replace_all);
    replace_all.print("7. Замена всех вхождений");

    cout << "=== Средние значения уровней языков ===" << endl;
    double sum_lambda1 = 0.0, sum_lambda2 = 0.0;

    for (const auto& alg : algorithms)
    {
        double lambda1 = alg.L * alg.V;
        double lambda2 = (alg.V_star * alg.V_star) / alg.V;
        sum_lambda1 += lambda1;
        sum_lambda2 += lambda2;
    }

    cout << std::fixed << std::setprecision(2);
    cout << "λ1 (средний): " << (sum_lambda1 / static_cast<double>(algorithms.size())) << endl;
    cout << "λ2 (средний): " << (sum_lambda2 / static_cast<double>(algorithms.size())) << endl;

    cout << endl << "=== Расчёт метрических характеристик ПС ===" << endl;

    auto calc_for_eta2star = [&](double eta2s, int n = 5, int v = 20) {
        cout << "\n-- η2* = " << static_cast<int>(eta2s) << " --" << endl;

        double k = eta2s / 8.0; // число модулей нижнего уровня (приближенно)
        cout << "k (прибл.) = η2*/8 = " << k << endl;

        int i = 1;
        if (k > 8.0) {
            i = static_cast<int>(std::floor(std::log(eta2s) / 3.0)) + 1;
        }
        cout << "число уровней иерархии i = " << i << endl;

        // Количество модулей на каждом уровне
        cout << "Модули по уровням (прибл.):" << endl;
        double denom_print = 1.0;
        for (int lvl = 0; lvl <= i - 1; ++lvl) {
            if (lvl == 0) {
                // верхний уровень — 1 модуль (сверху)
                cout << "  Уровень " << lvl+1 << ": 1" << endl;
                denom_print *= 8.0;
                continue;
            }
            double modules = eta2s / denom_print;
            cout << "  Уровень " << lvl+1 << ": " << modules << endl;
            denom_print *= 8.0;
        }

        // Общее число модулей K = η2*/8 + η2*/8^2 + ... + η2*/8^{i-1} + 1
        double K = 1.0; // +1 в формуле
        double denom = 8.0;
        for (int lvl = 1; lvl <= i - 1; ++lvl) {
            K += eta2s / denom;
            denom *= 8.0;
        }
        cout << "K (общее число модулей) ≈ " << std::fixed << std::setprecision(2) << K << endl;

        // N_k: N_k = 2 * eta_2k * log2(eta_2k), где eta_2k = eta2s * log2(eta2s)
        double eta_2k = eta2s * std::log2(eta2s);
        double N_k = 2.0 * eta_2k * std::log2(std::max(1.0, eta_2k));
        double N_total = K * N_k;
        cout << "N_k (длина модуля) ≈ " << N_k << ", N (длина ПС) ≈ " << N_total << endl;

        // V ≈ K * N_k * log2(2 * eta_2k)
        double V_total = K * N_k * std::log2(std::max(2.0, 2.0 * eta_2k));
        cout << "V (объем ПС) ≈ " << V_total << endl;

        // P = 3/8 * N
        double P = 3.0 / 8.0 * N_total;
        cout << "P (команды ассемблера) ≈ " << P << endl;

        // T_k = P / (n * v) = 3*N / (8*n*v)
        double T_k = P / (static_cast<double>(n) * static_cast<double>(v));
        cout << "T_k (календарное время, дней) при n=" << n << ", v=" << v << " => " << T_k << endl;

        // B0 = V / 3000
        double B0 = V_total / 3000.0;
        cout << "B0 (начальное число ошибок) ≈ " << B0 << endl;

        // τ задаётся как 0.5 * T_k согласно README
        double tau = 0.5 * T_k;
        // t_n = (τ / ln(B0)) * (1/2) * T_k  (по формуле из README)
        double t_n = NAN;
        if (B0 > 1.0) {
            double lnB0 = std::log(B0);
            t_n = (tau / lnB0) * 0.5 * T_k;
            cout << "t_n (надежность) ≈ " << t_n << "\n";
        } else {
            cout << "t_n (надежность): невозможно вычислить — B0 <= 1 (ln(B0) <= 0)" << endl;
        }

        return std::make_tuple(K, N_total, V_total, P, T_k, B0, tau, t_n);
    };

    // Заданные значения η2* по заданию
    std::vector<int> eta2stars = {300, 400, 512};
    for (int e : eta2stars) {
        calc_for_eta2star(static_cast<double>(e), 5, 20);
    }

    return 0;
}
