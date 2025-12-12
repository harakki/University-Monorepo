import hashlib
import secrets
import time
from dataclasses import dataclass, field
from enum import Enum
from typing import Optional, List, Dict, Tuple

from lib.extended_gcd import extended_gcd
from lib.ferma import is_probable_prime
from lib.pow_mod import pow_mod
from lib.utils import modinv


# ===================== КРИПТОГРАФИЯ RSA ДЛЯ СЛЕПОЙ ПОДПИСИ =====================

def generate_rsa_prime(bits: int = 512) -> int:
    """Генерация большого простого числа."""
    while True:
        candidate = secrets.randbits(bits)
        candidate |= (1 << (bits - 1)) | 1
        if is_probable_prime(candidate, k=20):
            return candidate


def generate_rsa_keys(bits: int = 512) -> Tuple[int, int, int, int, int]:
    """
    Генерация RSA ключей.
    
    Returns:
        (p, q, n, e, d) - простые числа, модуль, открытый и закрытый ключи
    """
    p = generate_rsa_prime(bits // 2)
    q = generate_rsa_prime(bits // 2)

    while p == q:
        q = generate_rsa_prime(bits // 2)

    n = p * q
    phi = (p - 1) * (q - 1)

    # Стандартная открытая экспонента
    e = 65537

    # Проверить взаимную простоту e и phi
    while True:
        gcd, _, _ = extended_gcd(e, phi)
        if gcd == 1:
            break
        e += 2

    # Вычислить закрытый ключ
    d = modinv(e, phi)

    return p, q, n, e, d


def rsa_sign(message: int, d: int, n: int) -> int:
    """RSA подпись: S = M^d mod n"""
    return pow_mod(message, d, n)


def rsa_verify(message: int, signature: int, e: int, n: int) -> bool:
    """RSA проверка подписи: S^e mod n == M"""
    return pow_mod(signature, e, n) == message


def blind_message(message: int, r: int, e: int, n: int) -> int:
    """
    Ослепление сообщения: B' = B * r^e mod n
    
    Args:
        message: исходное сообщение
        r: случайный множитель ослепления
        e: открытый ключ
        n: модуль RSA
    """
    r_e = pow_mod(r, e, n)
    return (message * r_e) % n


def unblind_signature(blinded_sig: int, r: int, n: int) -> int:
    """
    Снятие ослепления с подписи: S = S' * r^(-1) mod n
    
    Args:
        blinded_sig: подпись ослепленного сообщения
        r: множитель ослепления
        n: модуль RSA
    """
    r_inv = modinv(r, n)
    return (blinded_sig * r_inv) % n


def generate_blinding_factor(n: int) -> int:
    """Генерация случайного множителя ослепления, взаимно простого с n."""
    while True:
        r = secrets.randbelow(n - 2) + 2
        gcd, _, _ = extended_gcd(r, n)
        if gcd == 1:
            return r


# ===================== ВАРИАНТЫ ГОЛОСОВАНИЯ =====================

class VoteOption(Enum):
    """Варианты голосования."""
    YES = ("ДА", 1)
    NO = ("НЕТ", 2)
    ABSTAIN = ("ВОЗДЕРЖАЛСЯ", 3)


@dataclass
class Ballot:
    """Бюллетень для голосования."""
    voter_id: str
    vote: VoteOption
    timestamp: float

    def to_int(self, n: int) -> int:
        """Преобразование бюллетеня в число для подписи."""
        # Создать хеш от всех данных бюллетеня
        data = f"{self.voter_id}:{self.vote.value[1]}:{self.timestamp}"
        hash_bytes = hashlib.sha256(data.encode()).digest()
        # Взять только часть хеша, чтобы число было меньше n
        num = int.from_bytes(hash_bytes[:32], 'big')
        return num % (n - 1) + 1  # Число от 1 до n-1


@dataclass
class SignedBallot:
    """Подписанный бюллетень."""
    ballot: Ballot
    ballot_number: int  # Числовое представление
    signature: int

    def is_valid(self, e: int, n: int) -> bool:
        """Проверка подписи бюллетеня."""
        return rsa_verify(self.ballot_number, self.signature, e, n)


# ===================== СЕРВЕР ГОЛОСОВАНИЯ =====================

@dataclass
class VotingServer:
    """
    Сервер для анонимного голосования.
    
    Отвечает за:
    - Генерацию и хранение RSA ключей
    - Подписание ослепленных бюллетеней
    - Проверку и подсчёт голосов
    - Регистрацию избирателей
    """
    bit_length: int = 512

    p: int = 0
    q: int = 0
    n: int = 0
    e: int = 0
    d: int = 0

    registered_voters: Dict[str, bool] = field(default_factory=dict)  # id -> has_voted
    signed_requests: Dict[str, bool] = field(default_factory=dict)  # id -> has_got_signature
    submitted_ballots: List[SignedBallot] = field(default_factory=list)

    log: List[str] = field(default_factory=list)

    def __post_init__(self):
        self.registered_voters = {}
        self.signed_requests = {}
        self.submitted_ballots = []
        self.log = []

    def add_log(self, message: str):
        """Добавление записи в лог сервера."""
        timestamp = time.strftime("%H:%M:%S")
        self.log.append(f"[{timestamp}] СЕРВЕР: {message}")

    def initialize(self):
        """Инициализация сервера: генерация RSA ключей."""
        self.add_log("=" * 50)
        self.add_log("ИНИЦИАЛИЗАЦИЯ СЕРВЕРА ГОЛОСОВАНИЯ")
        self.add_log("=" * 50)

        self.add_log(f"Генерация {self.bit_length}-битных RSA ключей...")
        self.p, self.q, self.n, self.e, self.d = generate_rsa_keys(self.bit_length)

        self.add_log(f"p = {self.p}")
        self.add_log(f"q = {self.q}")
        self.add_log(f"n = p * q = {self.n}")
        self.add_log(f"φ(n) = (p-1)(q-1) = {(self.p - 1) * (self.q - 1)}")
        self.add_log(f"e (открытый ключ) = {self.e}")
        self.add_log(f"d (закрытый ключ) = {self.d}")
        self.add_log("Сервер инициализирован. Публикация (n, e).")

    def register_voter(self, voter_id: str) -> bool:
        """Регистрация избирателя."""
        if voter_id in self.registered_voters:
            self.add_log(f"Избиратель '{voter_id}' уже зарегистрирован")
            return False

        self.registered_voters[voter_id] = False
        self.signed_requests[voter_id] = False
        self.add_log(f"Избиратель '{voter_id}' зарегистрирован")
        return True

    def sign_blinded_ballot(self, voter_id: str, blinded_ballot: int) -> Optional[int]:
        """
        Подписание ослепленного бюллетеня.
        
        Args:
            voter_id: идентификатор избирателя
            blinded_ballot: ослепленный бюллетень
            
        Returns:
            Подпись или None, если избиратель не зарегистрирован или уже получил подпись
        """
        if voter_id not in self.registered_voters:
            self.add_log(f"! ОТКАЗ: Избиратель '{voter_id}' не зарегистрирован")
            return None

        if self.signed_requests.get(voter_id, False):
            self.add_log(f"! ОТКАЗ: Избиратель '{voter_id}' уже получил подпись")
            return None

        # Подписать ослепленный бюллетень
        blinded_signature = rsa_sign(blinded_ballot, self.d, self.n)
        self.signed_requests[voter_id] = True

        self.add_log(f"Подписан ослепленный бюллетень для '{voter_id}':")
        self.add_log(f"  B' = {blinded_ballot}")
        self.add_log(f"  S' = (B')^d (mod n) = {blinded_signature}")

        return blinded_signature

    def submit_ballot(self, signed_ballot: SignedBallot) -> Tuple[bool, str]:
        """
        Принятие подписанного бюллетеня.
        
        Args:
            signed_ballot: подписанный бюллетень
            
        Returns:
            (успех, сообщение)
        """
        # Проверить подпись
        if not signed_ballot.is_valid(self.e, self.n):
            self.add_log(f"! ОТКАЗ: Неверная подпись бюллетеня")
            return False, "Неверная подпись"

        # Проверить, не использовался ли этот бюллетень ранее
        for existing in self.submitted_ballots:
            if existing.ballot_number == signed_ballot.ballot_number:
                self.add_log("! ОТКАЗ: Бюллетень уже был использован")
                return False, "Бюллетень уже использован"

        self.submitted_ballots.append(signed_ballot)
        self.add_log(f"Принят бюллетень: голос = {signed_ballot.ballot.vote.value[0]}")
        self.add_log(f"  B = {signed_ballot.ballot_number}")
        self.add_log(f"  S = {signed_ballot.signature}")
        self.add_log(f"  Проверка: S^e (mod n) = {pow_mod(signed_ballot.signature, self.e, self.n)}")

        return True, "Голос принят"

    def count_votes(self) -> Dict[str, int]:
        """Подсчёт голосов."""
        results = {
            "ДА": 0,
            "НЕТ": 0,
            "ВОЗДЕРЖАЛСЯ": 0
        }

        for ballot in self.submitted_ballots:
            vote_name = ballot.ballot.vote.value[0]
            results[vote_name] += 1

        self.add_log("=" * 50)
        self.add_log("РЕЗУЛЬТАТЫ ГОЛОСОВАНИЯ")
        self.add_log("")
        self.add_log(f"Всего бюллетеней: {len(self.submitted_ballots)}")
        for option, count in results.items():
            self.add_log(f"  {option}: {count}")

        return results


# ===================== КЛИЕНТ ГОЛОСОВАНИЯ =====================

@dataclass
class VotingClient:
    """
    Клиент для анонимного голосования.
    
    Отвечает за:
    - Создание бюллетеня
    - Ослепление бюллетеня
    - Снятие ослепления с подписи
    - Отправку голоса на сервер
    """
    voter_id: str
    server: VotingServer

    ballot: Optional[Ballot] = None
    ballot_number: int = 0
    blinding_factor: int = 0
    blinded_ballot: int = 0
    blinded_signature: int = 0
    final_signature: int = 0

    log: List[str] = field(default_factory=list)

    def __post_init__(self):
        self.log = []

    def add_log(self, message: str):
        """Добавление записи в лог клиента."""
        timestamp = time.strftime("%H:%M:%S")
        entry = f"[{timestamp}] КЛИЕНТ ({self.voter_id}): {message}"
        self.log.append(entry)
        print("    " + entry)

    def register(self) -> bool:
        """Регистрация на сервере."""
        self.add_log("Регистрация на сервере...")
        result = self.server.register_voter(self.voter_id)
        if result:
            self.add_log("Зарегистрирован")
        else:
            self.add_log("Ошибка регистрации!")
        return result

    def create_ballot(self, vote: VoteOption):
        """Создание бюллетеня."""
        self.add_log(f"Создание бюллетеня с голосом: {vote.value[0]}")

        self.ballot = Ballot(
            voter_id=self.voter_id,
            vote=vote,
            timestamp=time.time()
        )

        self.ballot_number = self.ballot.to_int(self.server.n)
        self.add_log(f"Бюллетень B = {self.ballot_number}")

    def blind_ballot(self):
        """Ослепление бюллетеня."""
        self.add_log("=" * 40)
        self.add_log("ОСЛЕПЛЕНИЕ БЮЛЛЕТЕНЯ")
        self.add_log("=" * 40)

        # Сгенерировать множитель ослепления
        self.blinding_factor = generate_blinding_factor(self.server.n)
        self.add_log(f"Множитель ослепления r = {self.blinding_factor}")

        # Ослепить бюллетень
        self.blinded_ballot = blind_message(
            self.ballot_number,
            self.blinding_factor,
            self.server.e,
            self.server.n
        )

        r_e = pow_mod(self.blinding_factor, self.server.e, self.server.n)
        self.add_log(f"r^e (mod n) = {r_e}")
        self.add_log(f"B' = B * r^e (mod n) = {self.blinded_ballot}")

    def request_signature(self) -> bool:
        """Запрос подписи у сервера."""
        self.add_log("Отправка ослепленного бюллетеня на подпись...")

        signature = self.server.sign_blinded_ballot(self.voter_id, self.blinded_ballot)

        if signature is None:
            self.add_log("! Не удалось получить подпись!")
            return False

        self.blinded_signature = signature
        self.add_log(f"Получена подпись S' = {self.blinded_signature}")
        return True

    def unblind_signature(self):
        """Снятие ослепления с подписи."""
        self.add_log("=" * 40)
        self.add_log("СНЯТИЕ ОСЛЕПЛЕНИЯ")
        self.add_log("=" * 40)

        r_inv = modinv(self.blinding_factor, self.server.n)
        self.add_log(f"r^(-1) (mod n) = {r_inv}")

        self.final_signature = unblind_signature(
            self.blinded_signature,
            self.blinding_factor,
            self.server.n
        )

        self.add_log(f"S = S' * r^(-1) (mod n) = {self.final_signature}")

        # Проверка корректности подписи
        check = pow_mod(self.final_signature, self.server.e, self.server.n)
        self.add_log(f"Проверка: S^e (mod n) = {check}")
        self.add_log(f"Ожидалось B = {self.ballot_number}")
        self.add_log(f"Подпись корректна: {check == self.ballot_number}")

    def submit_vote(self) -> Tuple[bool, str]:
        """Отправка голоса на сервер."""
        self.add_log("=" * 40)
        self.add_log("ОТПРАВКА ГОЛОСА")
        self.add_log("=" * 40)

        signed_ballot = SignedBallot(
            ballot=self.ballot,
            ballot_number=self.ballot_number,
            signature=self.final_signature
        )

        success, message = self.server.submit_ballot(signed_ballot)

        if success:
            self.add_log("Голос успешно принят!")
        else:
            self.add_log(f"Ошибка: {message}")

        return success, message


def main():
    """Слепая подпись"""
    print("АНОНИМНОЕ ГОЛОСОВАНИЕ СО СЛЕПОЙ ПОДПИСЬЮ\n")

    print("[ЭТАП 1] Инициализация сервера")
    print("-" * 70)
    server = VotingServer(bit_length=512)
    server.initialize()
    for log_msg in server.log:
        print(log_msg)

    print("\n[ЭТАП 2] Регистрация избирателей")
    print("-" * 70)
    voters_data = [
        ("voter_001", VoteOption.YES),
        ("voter_002", VoteOption.NO),
        ("voter_003", VoteOption.YES),
        ("voter_004", VoteOption.ABSTAIN),
        ("voter_005", VoteOption.YES),
    ]

    clients = {}
    for voter_id, _ in voters_data:
        server.register_voter(voter_id)
        clients[voter_id] = VotingClient(voter_id, server)

    for log_msg in server.log[-len(voters_data):]:
        print(log_msg)

    print("\n[ЭТАП 3] Процесс голосования")
    print("-" * 70)

    for voter_id, vote_option in voters_data:
        print(f"\n>> Голосование избирателя '{voter_id}':")

        client = clients[voter_id]

        print("  - Создание бюллетеня...")
        client.create_ballot(vote_option)

        print("  - Ослепление бюллетеня...")
        client.blind_ballot()

        print("  - Запрос подписи у сервера...")
        client.request_signature()

        print("  - Снятие ослепления...")
        client.unblind_signature()

        print("  - Отправка голоса...")
        success, message = client.submit_vote()
        if success:
            print(f"  + Голос успешно принят!\n")
        else:
            print(f"  ! Ошибка: {message}\n")

    print("\n[ЭТАП 4] Подсчёт результатов")
    print("-" * 70)
    results = server.count_votes()
    for log_msg in server.log[-6:]:
        print(log_msg)


if __name__ == "__main__":
    main()
