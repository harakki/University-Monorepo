import math

from .pow_mod import pow_mod


def baby_step_giant_step(a: int, y: int, p: int) -> int | None:
    """
    Решение дискретного логарифма y = a^x mod p методом 'Шаг младенца, шаг великана'.

    Args:
        a: основание
        y: результат
        p: модуль (должен быть простым)
    Returns:
        x: None или такой, что a^x mod p = y
    """
    m = math.isqrt(p) + 1

    baby_steps = {}
    value = y % p
    for j in range(m):
        baby_steps[value] = j
        value = (value * a) % p

    am = pow_mod(a, m, p)
    value = 1
    for i in range(1, m + 1):
        value = (value * am) % p
        if value in baby_steps:
            j = baby_steps[value]
            x = i * m - j
            if x < p:
                return x

    return None
