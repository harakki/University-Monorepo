#include <iostream>
#include <random>
#include <vector>
#include <cmath>
#include <iomanip>

using std::cout, std::endl;

class ProgramSimulator
{
public:
    explicit ProgramSimulator(int dictionary_size) : eta(dictionary_size),
                                                     rng(std::random_device{}())
    {
    }

    int simulateOnce()
    {
        std::vector<bool> used(eta, false);
        int L = 0; // Длина программы
        int remaining = eta;

        std::uniform_int_distribution<int> dist(0, eta - 1);

        while (remaining > 0)
        {
            int symbol = dist(rng);
            L++;

            if (!used[symbol])
            {
                used[symbol] = true;
                remaining--;
            }
        }

        return L;
    }

    void runSimulation(int num_experiments = 1000)
    {
        std::vector<int> lengths;
        double sum_L = 0.0;

        for (int i = 0; i < num_experiments; i++)
        {
            int L = simulateOnce();
            lengths.push_back(L);
            sum_L += L;
        }

        // Статистические оценки
        double mean_L = sum_L / num_experiments;

        // Дисперсия
        double sum_sq_diff = 0.0;
        for (int L : lengths)
        {
            sum_sq_diff += (L - mean_L) * (L - mean_L);
        }
        double variance = sum_sq_diff / num_experiments;
        double std_dev = std::sqrt(variance);

        // Относительная ожидаемая погрешность
        double delta = std_dev / mean_L;

        // Теоретические значения (формулы Холстеда)
        // L_теор = η * ln(η) для задачи коллекционера купонов
        double theoretical_L = eta * std::log(eta) + 0.5772 * eta;
        // Постоянная Эйлера-Маскерони

        cout << "=== Результаты для η = " << eta << " ===" << endl;
        cout << "Количество экспериментов: " << num_experiments << endl;
        cout << std::fixed << std::setprecision(2);
        cout << "Средняя длина программы L: " << mean_L << endl;
        cout << "Дисперсия D(L): " << variance << endl;
        cout << "Среднеквадратическое отклонение σ: " << std_dev << endl;
        cout << "Относительная погрешность δ: " << delta << endl;
        cout << "Теоретическая длина L_теор: " << theoretical_L << endl;
        cout << "Отклонение от теории: " << std::abs(mean_L - theoretical_L) <<
            endl;
        cout << endl;
    }

private:
    int eta; // Длина словаря программы
    std::mt19937 rng;
};

int main()
{
    cout << "Вероятностное моделирование метрических характеристик программ"
        << endl;
    cout << "=============================================================="
        << endl;
    cout << endl;

    // Эксперименты для разных значений η
    std::vector<int> eta_values = {16, 32, 64, 128};

    for (int eta : eta_values)
    {
        ProgramSimulator sim(eta);
        sim.runSimulation(1000);
    }

    cout << "=== Анализ программы-симулятора ===" << endl;
    cout << "Для анализа программы необходимо:" << endl;
    cout << "1. Посчитать длину словаря (η) - количество уникальных операторов и "
        "операндов" << endl;
    cout << "2. Посчитать длину программы (N) - общее количество операторов и "
        "операндов" << endl;
    cout << "3. Использовать формулу L = η * ln(η) для прогнозирования длины"
        << endl;
    cout << endl;
}