#include <iostream>
#include <vector>
#include <cmath>
#include <iomanip>

using std::cout, std::endl;

// Метрики Холстеда
struct HalsteadMetrics
{
    int eta1; // Число отдельных операторов
    int eta2; // Число отдельных операндов
    int eta2_star; // η2* - число единых по смыслу входных и выходных параметров
    int N1; // Общее число вхождений операторов
    int N2; // Общее число вхождений операндов
    int eta; // Длина словаря
    int N; // Длина реализации
    double N_star; // Предсказанная длина по Холстеду
    double V_star; // Потенциальный объем
    double V; // Объем реализации
    double L; // Уровень программы через потенциальный объем
    double L_hat; // Уровень программы по реализации
    double I; // Интеллектуальное содержание
    double T1_star; // Прогнозируемое время через потенциальный объем
    double T2_star; // Прогнозируемое время через длину по Холстеду
    double T3_star; // Прогнозируемое время через метрические характеристики

    void calculate(double S = 18.0)
    {
        eta = eta1 + eta2;
        N = N1 + N2;

        // N* = η1 * log2(η1) + η2 * log2(η2)
        N_star = eta1 * std::log2(eta1) + eta2 * std::log2(eta2);

        // V* = (2 + η2*) * log2(2 + η2*)
        V_star = (2.0 + eta2_star) * std::log2(2.0 + eta2_star);

        // V = N * log2(η)
        V = N * std::log2(eta);

        // L = V* / V
        L = V_star / V;

        // L^ = (2/η1) * (η2/N2)
        L_hat = (2.0 / eta1) * (eta2 / static_cast<double>(N2));

        // I = (2/η1) * (η2/N2) * (N1+N2) * log2(η1+η2)
        I = (2.0 / eta1) * (eta2 / static_cast<double>(N2)) * (N1 + N2) * std::log2(
            eta1 + eta2);

        // T1* = V^2 / (S * V*)
        T1_star = (V * V) / (S * V_star);

        // T2* = (η1 * N2 * (η1*log2(η1) + η2*log2(η2)) * log2(η)) / (2 * S * η2)
        T2_star = (eta1 * N2 * (eta1 * std::log2(eta1) + eta2 * std::log2(eta2)) *
            std::log2(eta)) / (2.0 * S * eta2);

        // T3* = (η1 * N2 * N * log2(η)) / (2 * S * η2)
        T3_star = (eta1 * N2 * N * std::log2(eta)) / (2.0 * S * eta2);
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
    cout << "Вычисление метрических характеристик реализаций алгоритмов" <<
        endl;
    cout << "==========================================================" <<
        endl;
    cout << endl;

    std::vector<HalsteadMetrics> algorithms;

    // 1. Минимальный элемент массива
    HalsteadMetrics min_elem;
    min_elem.eta1 = 6; // =, <, [], for, return, if
    min_elem.eta2 = 5; // arr, n, i, min, min_idx
    min_elem.eta2_star = 3; // arr, n (входные), min_idx (выходной)
    min_elem.N1 = 15;
    min_elem.N2 = 20;
    min_elem.calculate();
    algorithms.push_back(min_elem);
    min_elem.print("1. Минимальный элемент массива");

    // 2. Сортировка пузырьком
    HalsteadMetrics bubble_sort;
    bubble_sort.eta1 = 7; // =, <, [], for, if, swap, --
    bubble_sort.eta2 = 6; // arr, n, i, j, temp, swapped
    bubble_sort.eta2_star = 2; // arr, n
    bubble_sort.N1 = 25;
    bubble_sort.N2 = 35;
    bubble_sort.calculate();
    algorithms.push_back(bubble_sort);
    bubble_sort.print("2. Сортировка пузырьком");

    // 3. Бинарный поиск
    HalsteadMetrics binary_search;
    binary_search.eta1 = 8; // =, <, >, [], while, if, return, /
    binary_search.eta2 = 6; // arr, n, target, left, right, mid
    binary_search.eta2_star = 3; // arr, n, target (входные)
    binary_search.N1 = 18;
    binary_search.N2 = 25;
    binary_search.calculate();
    algorithms.push_back(binary_search);
    binary_search.print("3. Бинарный поиск");

    // 4. Минимальный элемент 2D массива
    HalsteadMetrics min_2d;
    min_2d.eta1 = 7; // =, <, [], for, return, if
    min_2d.eta2 = 7; // arr, rows, cols, i, j, min, min_i, min_j
    min_2d.eta2_star = 4; // arr, rows, cols (входные), min_i, min_j (выходные)
    min_2d.N1 = 22;
    min_2d.N2 = 32;
    min_2d.calculate();
    algorithms.push_back(min_2d);
    min_2d.print("4. Минимальный элемент 2D массива");

    // 5. Обратный порядок массива
    HalsteadMetrics reverse_array;
    reverse_array.eta1 = 5; // =, <, [], for, swap
    reverse_array.eta2 = 5; // arr, n, i, temp
    reverse_array.eta2_star = 2; // arr, n
    reverse_array.N1 = 12;
    reverse_array.N2 = 18;
    reverse_array.calculate();
    algorithms.push_back(reverse_array);
    reverse_array.print("5. Обратный порядок массива");

    // 6. Циклический сдвиг влево
    HalsteadMetrics cyclic_shift;
    cyclic_shift.eta1 = 6; // =, <, [], for, %, -
    cyclic_shift.eta2 = 6; // arr, n, shift, i, temp
    cyclic_shift.eta2_star = 3; // arr, n, shift
    cyclic_shift.N1 = 16;
    cyclic_shift.N2 = 24;
    cyclic_shift.calculate();
    algorithms.push_back(cyclic_shift);
    cyclic_shift.print("6. Циклический сдвиг влево");

    // 7. Замена всех вхождений
    HalsteadMetrics replace_all;
    replace_all.eta1 = 5; // =, ==, [], for, if
    replace_all.eta2 = 6; // arr, n, old_val, new_val, i
    replace_all.eta2_star = 4; // arr, n, old_val, new_val
    replace_all.N1 = 14;
    replace_all.N2 = 21;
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
    cout << "λ1 (средний): " << sum_lambda1 / algorithms.size() << endl;
    cout << "λ2 (средний): " << sum_lambda2 / algorithms.size() << endl;
}