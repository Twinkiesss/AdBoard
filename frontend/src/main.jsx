import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  Activity, ArrowDownLeft, ArrowUpRight, Bell, Check, ChevronDown,
  ChevronLeft, ChevronRight, CircleHelp, Coins, ExternalLink, Grid2X2,
  LayoutDashboard, LogOut, Menu, RefreshCw, Shield, Sparkles, Wallet, X
} from 'lucide-react';
import './styles.css';

const API = '/api';

const money = value =>
  `${Number(value ?? 0).toLocaleString('ru-RU', {
    maximumFractionDigits: 2
  })} ₽`;

const date = value =>
  value ? new Date(value).toLocaleDateString('ru-RU') : '—';

const statusLabel = value =>
  ({
    FREE: 'Свободен',
    OCCUPIED: 'Занят',
    OVERLAPPED: 'Перекрыт',
    ACTIVE: 'Активна',
    EXPIRED: 'Истекла',
    PENDING: 'На рассмотрении',
    APPROVED: 'Одобрена',
    REJECTED: 'Отклонена'
  }[value] || value || '—');

function App() {
  const [token, setToken] = useState(
    localStorage.getItem('adboard_token') || ''
  );

  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('adboard_user') || 'null');
    } catch {
      return null;
    }
  });

  const [page, setPage] = useState('board');
  const [boards, setBoards] = useState([]);
  const [boardId, setBoardId] = useState('');
  const [slots, setSlots] = useState([]);
  const [ads, setAds] = useState([]);
  const [placements, setPlacements] = useState([]);
  const [placementWidth, setPlacementWidth] = useState(2);
  const [placementHeight, setPlacementHeight] = useState(2);
  const [placementTitle, setPlacementTitle] = useState('');
  const [placementImage, setPlacementImage] = useState(null);
  const [placementColor, setPlacementColor] = useState('#7667E8');
  const [placementDays, setPlacementDays] = useState(10);
  const [placementStart, setPlacementStart] = useState(null);
  const [rentals, setRentals] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [users, setUsers] = useState([]);
  const [reports, setReports] = useState([]);
  const [overlaps, setOverlaps] = useState([]);
  const [selected, setSelected] = useState(null);
  const [days, setDays] = useState(10);
  const [price, setPrice] = useState(null);
  const [coefficient, setCoefficient] = useState('1.5');
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState(null);
  const [authMode, setAuthMode] = useState('login');
  const [auth, setAuth] = useState({ login: '', password: '' });
  const [mobileOpen, setMobileOpen] = useState(false);
  const [topUpAmount, setTopUpAmount] = useState('1000');
  const [selectedPlacement, setSelectedPlacement] = useState(null);

  const request = useCallback(async (path, options = {}) => {
    const headers = {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers
    };

    const response = await fetch(`${API}${path}`, {
      ...options,
      headers
    });

    const raw = await response.text();

    let body = null;

    try {
      body = raw ? JSON.parse(raw) : null;
    } catch {
      body = raw;
    }

    if (!response.ok) {
      throw new Error(
        body?.message || body?.error || `Ошибка ${response.status}`
      );
    }

    return body;
  }, [token]);

  const toast = (message, type = 'success') => {
    setNotice({ message, type });
    window.setTimeout(() => setNotice(null), 4200);
  };

  const loadPublic = useCallback(async () => {
    try {
      const [b, a] = await Promise.all([
        request('/boards?page=0&size=100'),
        request('/ads?page=0&size=500')
      ]);

      const boardItems = b?.content || b || [];

      setBoards(boardItems);
      setAds(a?.content || a || []);

      if (!boardId && boardItems.length) {
        setBoardId(String(boardItems[0].id));
      }
    } catch (e) {
      toast(`Не удалось загрузить доску: ${e.message}`, 'error');
    }
  }, [request, boardId]);

  const loadBoard = useCallback(async () => {
    if (!boardId) return;

    try {
      const data = await request(
        `/slots/board/${boardId}?page=0&size=500&sort=id,asc`
      );

      setSlots(data?.content || data || []);
    } catch (e) {
      toast(`Не удалось загрузить слоты: ${e.message}`, 'error');
    }
  }, [request, boardId]);

  const loadPlacements = useCallback(async () => {
    if (!boardId) return;

    try {
      const data = await request(`/placements/board/${boardId}`);
      setPlacements(data || []);
    } catch (e) {
      toast(`Не удалось загрузить размещения: ${e.message}`, 'error');
    }
  }, [request, boardId]);

  const loadAccount = useCallback(async () => {
    if (!user?.id) return;

    const tasks = [
      ['rentals', `/rentals/user/${user.id}`],
      ['transactions', `/transactions/user/${user.id}`],
      ['notifications', `/notifications/user/${user.id}`]
    ];

    for (const [key, path] of tasks) {
      try {
        const data = await request(path);

        if (key === 'rentals') setRentals(data || []);
        if (key === 'transactions') setTransactions(data || []);
        if (key === 'notifications') setNotifications(data || []);
      } catch (e) {
        console.warn(`Не удалось загрузить ${key}`, e.message);
      }
    }

    try {
      const fresh = await request(`/users/${user.id}`);

      setUser(fresh);
      localStorage.setItem('adboard_user', JSON.stringify(fresh));
    } catch {
      // Профиль может быть недоступен.
    }
  }, [request, user?.id]);

  const loadAdmin = useCallback(async () => {
    if (user?.role !== 'ADMIN') return;

    const tasks = [
      ['users', '/users'],
      ['reports', '/reports'],
      ['overlaps', '/overlaps']
    ];

    for (const [key, path] of tasks) {
      try {
        const data = await request(path);

        if (key === 'users') setUsers(data || []);
        if (key === 'reports') setReports(data || []);
        if (key === 'overlaps') setOverlaps(data || []);
      } catch (e) {
        console.warn(e.message);
      }
    }
  }, [request, user?.role]);

  useEffect(() => {
    loadPublic();
  }, []);

  useEffect(() => {
    loadBoard();
    loadPlacements();
    setSelected(null);
    setSelectedPlacement(null);
    setPrice(null);
    setPlacementStart(null);
  }, [boardId]);

  useEffect(() => {
    if (token && user) {
      loadAccount();
      loadAdmin();
    }
  }, [token, user?.id, user?.role]);

  const currentBoard = boards.find(
    b => String(b.id) === String(boardId)
  );

  const adByRental = useMemo(
    () => new Map(ads.map(a => [String(a.rentalId), a])),
    [ads]
  );

  const counts = useMemo(
    () =>
      slots.reduce((acc, slot) => {
        const key = slot.status || 'UNKNOWN';
        acc[key] = (acc[key] || 0) + 1;
        return acc;
      }, {}),
    [slots]
  );

  const selectedAd = selected
    ? adByRental.get(String(selected.rentalId))
    : null;

  async function submitAuth(event) {
    event.preventDefault();
    setBusy(true);

    try {
      if (authMode === 'register') {
        await request('/users/register', {
          method: 'POST',
          body: JSON.stringify(auth)
        });

        toast('Аккаунт создан. Теперь войдите в систему.');
        setAuthMode('login');
      } else {
        const result = await request('/auth/login', {
          method: 'POST',
          body: JSON.stringify(auth)
        });

        setToken(result.token);
        setUser(result.user);

        localStorage.setItem('adboard_token', result.token);
        localStorage.setItem(
          'adboard_user',
          JSON.stringify(result.user)
        );

        setPage('board');
        toast(`Добро пожаловать, ${result.user.login}!`);
      }
    } catch (e) {
      toast(e.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  function logout() {
    setToken('');
    setUser(null);

    localStorage.removeItem('adboard_token');
    localStorage.removeItem('adboard_user');

    setPage('board');
    setRentals([]);
    setTransactions([]);
    setNotifications([]);

    toast('Вы вышли из аккаунта');
  }

  async function calculatePrice() {
    if (!selected) return;

    setBusy(true);

    try {
      const result = await request(
        `/slots/${selected.id}/price?days=${days}`
      );

      setPrice(
        typeof result === 'number' ? result : Number(result)
      );
    } catch (e) {
      toast(e.message, 'error');
    } finally {
      setBusy(false);
    }
  }
  async function topUp() {
    const amount = Number(topUpAmount);

    if (!Number.isFinite(amount) || amount <= 0) {
      toast('Введите положительную сумму', 'error');
      return;
    }

    setBusy(true);

    try {
      const newBalance = await request(
        `/users/${user.id}/top-up`,
        {
          method: 'POST',
          body: JSON.stringify({ amount })
        }
      );

      const updatedUser = {
        ...user,
        balance: Number(newBalance)
      };

      setUser(updatedUser);
      localStorage.setItem(
        'adboard_user',
        JSON.stringify(updatedUser)
      );

      await loadAccount();
      toast(`Баланс пополнен на ${money(amount)}`);
    } catch (e) {
      toast(e.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  async function performOverlap() {
    if (!selected) return;

    setBusy(true);

    try {
      const result = await request('/overlaps', {
        method: 'POST',
        body: JSON.stringify({
          slotId: selected.id,
          coefficient: Number(coefficient)
        })
      });

      toast(result?.message || 'Перекрытие выполнено');

      await loadBoard();
      await loadAccount();
      await loadAdmin();

      setSelected(null);
    } catch (e) {
      toast(e.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  async function createPlacement() {
    if (!user) {
      toast('Сначала войдите в аккаунт', 'error');
      return;
    }

    if (!placementStart) {
      toast('Выберите начальную ячейку прямоугольника на доске', 'error');
      return;
    }

    if (!placementTitle.trim()) {
      toast('Введите название объявления', 'error');
      return;
    }

    setBusy(true);

    try {
      let imageUrl = null;

      if (placementImage) {
        const formData = new FormData();
        formData.append('file', placementImage);

        const uploadResponse = await fetch(`${API}/uploads/images`, {
          method: 'POST',
          headers: token ? { Authorization: `Bearer ${token}` } : {},
          body: formData
        });

        const uploadRaw = await uploadResponse.text();
        let uploadBody = null;

        try {
          uploadBody = uploadRaw ? JSON.parse(uploadRaw) : null;
        } catch {
          uploadBody = null;
        }

        if (!uploadResponse.ok) {
          throw new Error(
            uploadBody?.message ||
            uploadBody?.error ||
            `Не удалось загрузить изображение (${uploadResponse.status})`
          );
        }

        imageUrl = uploadBody?.imageUrl;
        if (!imageUrl) {
          throw new Error('Сервер не вернул адрес загруженного изображения');
        }
      }

      await request('/placements', {
        method: 'POST',
        body: JSON.stringify({
          boardId: Number(boardId),
          startRow: placementStart.rowNum,
          startCol: placementStart.colNum,
          width: Number(placementWidth),
          height: Number(placementHeight),
          days: Number(placementDays),
          title: placementTitle.trim(),
          content: '',
          color: placementColor,
          targetUrl: '',
          imageUrl
        })
      });

      toast('Объявление размещено. Занятые клетки перекрыты, свободные — арендованы.');
      setPlacementStart(null);
      setPlacementTitle('');
      setPlacementImage(null);

      await loadBoard();
      await loadPlacements();
      await loadAccount();
      await loadPublic();
    } catch (e) {
      toast(e.message, 'error');
    } finally {
      setBusy(false);
    }
  }


  async function markRead(id) {
    try {
      await request(`/notifications/${id}/read`, {
        method: 'PATCH'
      });

      setNotifications(old =>
        old.map(n =>
          n.id === id ? { ...n, isRead: true } : n
        )
      );
    } catch (e) {
      toast(e.message, 'error');
    }
  }

  async function releaseExpired() {
    try {
      const result = await request('/rentals/release-expired', {
        method: 'POST'
      });

      toast(
        `Освобождено слотов: ${result?.releasedCount ?? 0}`
      );

      await loadBoard();
      await loadAdmin();
    } catch (e) {
      toast(e.message, 'error');
    }
  }

  const nav = [
    {
      id: 'board',
      label: 'Рекламная доска',
      icon: Grid2X2
    },
    ...(user
      ? [
          {
            id: 'profile',
            label: 'Личный кабинет',
            icon: LayoutDashboard
          },
          {
            id: 'rentals',
            label: 'Мои аренды',
            icon: Activity
          },
          {
            id: 'finance',
            label: 'Финансы',
            icon: Wallet
          },
          {
            id: 'notifications',
            label: 'Уведомления',
            icon: Bell
          }
        ]
      : [])
  ];

  if (user?.role === 'ADMIN') {
    nav.push({
      id: 'admin',
      label: 'Администрирование',
      icon: Shield
    });
  }
    return (
      <div className="app-shell">
        <aside className={`sidebar ${mobileOpen ? 'sidebar-open' : ''}`}>
          <div className="brand">
            <div className="brand-mark"><Grid2X2 size={21}/></div>
            <div>
              <b>AdBoard</b>
              <span>SPONSOR PLATFORM</span>
            </div>
            <button className="icon-button mobile-close" onClick={() => setMobileOpen(false)}>
              <X size={18}/>
            </button>
          </div>

          <div className="workspace-label">РАБОЧЕЕ ПРОСТРАНСТВО</div>

          <nav>
            {nav.map(item => (
              <button
                key={item.id}
                className={`nav-item ${page === item.id ? 'active' : ''}`}
                onClick={() => {
                  setPage(item.id);
                  setMobileOpen(false);
                }}
              >
                <item.icon size={18}/>
                <span>{item.label}</span>
                {item.id === 'notifications' &&
                  notifications.some(n => !n.isRead) && <i className="nav-dot"/>
                }
              </button>
            ))}
          </nav>

          <div className="sidebar-bottom">
            {user ? (
              <div className="user-mini">
                <div className="avatar">{user.login?.slice(0, 1).toUpperCase()}</div>
                <div className="user-mini-info">
                  <b>{user.login}</b>
                  <span>{user.role === 'ADMIN' ? 'Администратор' : 'Рекламодатель'}</span>
                </div>
                <button className="icon-button" title="Выйти" onClick={logout}>
                  <LogOut size={17}/>
                </button>
              </div>
            ) : (
              <div className="guest-note">Вы просматриваете доску как гость.</div>
            )}
          </div>
        </aside>

        {mobileOpen && (
          <div className="mobile-scrim" onClick={() => setMobileOpen(false)}/>
        )}

        <main className="main-area">
          <header className="topbar">
            <button className="icon-button mobile-menu" onClick={() => setMobileOpen(true)}>
              <Menu size={20}/>
            </button>

            <div className="breadcrumbs">
              Платформа <span>/</span>
              <b>{nav.find(n => n.id === page)?.label || 'Панель'}</b>
            </div>

            <div className="top-actions">
              <span className="system-status"><i/> Система активна</span>

              {user ? (
                <>
                  <button className="balance-pill" onClick={() => setPage('finance')}>
                    <Wallet size={15}/>{money(user.balance)}
                  </button>
                  <button className="avatar top-avatar" onClick={() => setPage('profile')}>
                    {user.login?.slice(0, 1).toUpperCase()}
                  </button>
                </>
              ) : (
                <button
                  className="button button-primary button-small"
                  onClick={() => {
                    setPage('auth');
                    setAuthMode('login');
                  }}
                >
                  Войти
                </button>
              )}
            </div>
          </header>

          <div className="content">
            {page === 'auth' && (
              <section className="auth-wrap">
                <div className="auth-card">
                  <div className="auth-symbol"><Grid2X2 size={25}/></div>
                  <div className="eyebrow">ADBOARD ACCOUNT</div>

                  <h1>
                    {authMode === 'login' ? 'С возвращением' : 'Создать аккаунт'}
                  </h1>

                  <p className="muted">
                    {authMode === 'login'
                      ? 'Войдите, чтобы управлять рекламными размещениями.'
                      : 'Зарегистрируйтесь как рекламодатель.'}
                  </p>

                  <form onSubmit={submitAuth} className="form-stack">
                    <label>
                      Логин
                      <input
                        required
                        minLength="3"
                        value={auth.login}
                        onChange={e => setAuth({...auth, login: e.target.value})}
                        placeholder="Ваш логин"
                        autoComplete="username"
                      />
                    </label>

                    <label>
                      Пароль
                      <input
                        required
                        minLength="8"
                        type="password"
                        value={auth.password}
                        onChange={e => setAuth({...auth, password: e.target.value})}
                        placeholder="Не менее 8 символов"
                        autoComplete={
                          authMode === 'login'
                            ? 'current-password'
                            : 'new-password'
                        }
                      />
                    </label>

                    <button
                      className="button button-primary button-wide"
                      disabled={busy}
                    >
                      {busy
                        ? 'Подождите…'
                        : authMode === 'login'
                          ? 'Войти в аккаунт'
                          : 'Зарегистрироваться'}
                    </button>
                  </form>

                  <div className="auth-switch">
                    {authMode === 'login'
                      ? 'Ещё нет аккаунта?'
                      : 'Уже зарегистрированы?'}

                    {' '}

                    <button onClick={() =>
                      setAuthMode(authMode === 'login' ? 'register' : 'login')
                    }>
                      {authMode === 'login' ? 'Создать аккаунт' : 'Войти'}
                    </button>
                  </div>
                </div>
              </section>
            )}

            {page === 'board' && (
              <>
                <div className="page-heading">
                  <div>
                    <div className="eyebrow">LIVE INVENTORY</div>
                    <h1>Рекламная доска</h1>
                    <p className="muted">
                      Выберите ячейку, чтобы посмотреть её параметры и стоимость размещения.
                    </p>
                  </div>

                  <button
                    className="button button-secondary"
                    onClick={() => {
                      loadPublic();
                      loadBoard();
                      loadPlacements();
                    }}
                  >
                    <RefreshCw size={15}/> Обновить
                  </button>
                </div>

                <section className="stats-grid">
                  <Stat icon={Grid2X2} label="Всего слотов" value={slots.length}/>
                  <Stat icon={Check} label="Свободно" value={counts.FREE || 0} tone="green"/>
                  <Stat
                    icon={Activity}
                    label="Занято"
                    value={(counts.OCCUPIED || 0) + (counts.OVERLAPPED || 0)}
                    tone="purple"
                  />
                  <Stat icon={Sparkles} label="Объявлений" value={ads.length}/>
                </section>

                <section className="panel board-panel">
                  <div className="panel-header">
                    <div>
                      <h2>Визуализация</h2>
                      <p>Состояние слотов в реальном времени после обновления</p>
                    </div>

                    <div className="board-controls">
                      <select
                        value={boardId}
                        onChange={e => setBoardId(e.target.value)}
                      >
                        {boards.map(b => (
                          <option key={b.id} value={b.id}>
                            {b.name || `Доска ${b.id}`}
                          </option>
                        ))}
                      </select>

                      <button className="icon-button" onClick={loadBoard} title="Обновить слоты">
                        <RefreshCw size={16}/>
                      </button>
                    </div>
                  </div>

                  <div className="legend">
                    <span><i className="free"/> Свободен</span>
                    <span><i className="occupied"/> Занят</span>
                    <span><i className="overlapped"/> Перекрыт</span>
                    <span><i className="chosen"/> Выбран</span>
                  </div>

                  {slots.length ? (
                    <div className="board-scroll">
                      <div
                        className="slot-grid"
                        style={{
                          gridTemplateColumns: `repeat(${Number(currentBoard?.cols) || 10}, minmax(48px, 1fr))`,
                          gridTemplateRows: `repeat(${Number(currentBoard?.rows) || 10}, minmax(58px, 1fr))`
                        }}
                      >
                        {slots.map(slot => (
                          <button
                            key={slot.id}
                            title={`Ячейка ${slot.rowNum}:${slot.colNum} · ${statusLabel(slot.status)}`}
                            onClick={() => {
                              setPlacementStart(slot);
                              setSelected(slot);
                              setSelectedPlacement(null);
                              setPrice(null);
                            }}
                            className={`slot-cell ${
                              String(selected?.id) === String(slot.id)
                                ? 'selected'
                                : (slot.status || 'FREE').toLowerCase()
                            }`}
                            style={{
                              gridColumn: slot.colNum,
                              gridRow: slot.rowNum
                            }}
                          >
                                                        <span>{slot.rowNum}:{slot.colNum}</span>
                                                      </button>
                                                    ))}

                                                    {placements
                                                      .filter(p => p.status === 'ACTIVE')
                                                      .flatMap(p => {
                                                        const cellSet = new Set(
                                                          (p.cells || []).map(c => `${c.rowNum}:${c.colNum}`)
                                                        );

                                                        return (p.cells || []).map(cell => {
                                                          const hasTop = cellSet.has(`${cell.rowNum - 1}:${cell.colNum}`);
                                                          const hasBottom = cellSet.has(`${cell.rowNum + 1}:${cell.colNum}`);
                                                          const hasLeft = cellSet.has(`${cell.rowNum}:${cell.colNum - 1}`);
                                                          const hasRight = cellSet.has(`${cell.rowNum}:${cell.colNum + 1}`);

                                                          const borderColor =
                                                            selectedPlacement?.id === p.id
                                                              ? '#ffffff'
                                                              : 'rgba(255, 255, 255, 0.8)';

                                                          const borderStyle = {
                                                            borderTop: hasTop ? 'none' : `2px solid ${borderColor}`,
                                                            borderBottom: hasBottom ? 'none' : `2px solid ${borderColor}`,
                                                            borderLeft: hasLeft ? 'none' : `2px solid ${borderColor}`,
                                                            borderRight: hasRight ? 'none' : `2px solid ${borderColor}`,
                                                            borderRadius: [
                                                              !hasTop && !hasLeft ? '8px' : '0px',
                                                              !hasTop && !hasRight ? '8px' : '0px',
                                                              !hasBottom && !hasRight ? '8px' : '0px',
                                                              !hasBottom && !hasLeft ? '8px' : '0px'
                                                            ].join(' '),
                                                            marginTop: hasTop ? '-3px' : '2px',
                                                            marginBottom: hasBottom ? '-3px' : '2px',
                                                            marginLeft: hasLeft ? '-3px' : '2px',
                                                            marginRight: hasRight ? '-3px' : '2px'
                                                          };

                                                          const colOffset = cell.colNum - p.startCol;
                                                          const rowOffset = cell.rowNum - p.startRow;

                                                          return (
                                                            <button
                                                              key={`placement-${p.id}-${cell.rowNum}-${cell.colNum}`}
                                                              className={`placement-rectangle ${
                                                                selectedPlacement?.id === p.id ? 'placement-selected' : ''
                                                              }`}
                                                              style={{
                                                                gridColumn: cell.colNum,
                                                                gridRow: cell.rowNum,
                                                                backgroundColor: p.color || '#7667E8',
                                                                position: 'relative',
                                                                padding: 0,
                                                                overflow: 'hidden',
                                                                zIndex: 3,
                                                                ...borderStyle
                                                              }}
                                                              title={`${p.title} · ячейка ${cell.rowNum}:${cell.colNum}. Нажмите, чтобы выбрать её началом нового размещения.`}
                                                              onClick={() => {
                                                                setSelectedPlacement(p);
                                                                setSelected(null);
                                                                setPlacementStart({
                                                                  rowNum: cell.rowNum,
                                                                  colNum: cell.colNum
                                                                });
                                                                setPrice(null);
                                                              }}
                                                            >
                                                              {p.imageUrl ? (
                                                                <img
                                                                  src={p.imageUrl}
                                                                  alt={p.title}
                                                                  draggable={false}
                                                                  style={{
                                                                    position: 'absolute',
                                                                    pointerEvents: 'none',
                                                                    maxWidth: 'none',
                                                                    width: `calc(${p.width * 100}% + ${(p.width - 1) * 5}px - ${
                                                                      (hasLeft ? 3 : -2) + (hasRight ? 3 : -2)
                                                                    }px)`,
                                                                    height: `calc(${p.height * 100}% + ${(p.height - 1) * 5}px - ${
                                                                      (hasTop ? 3 : -2) + (hasBottom ? 3 : -2)
                                                                    }px)`,
                                                                    left: `calc(${-colOffset * 100}% - ${colOffset * 5}px + ${
                                                                      hasLeft ? 3 : -2
                                                                    }px)`,
                                                                    top: `calc(${-rowOffset * 100}% - ${rowOffset * 5}px + ${
                                                                      hasTop ? 3 : -2
                                                                    }px)`,
                                                                    objectFit: 'cover'
                                                                  }}
                                                                />
                                                              ) : (
                                                                <b>{p.title}</b>
                                                              )}
                                                            </button>
                                                          );
                                                        });
                                                      })}
                                                  </div>
                                                </div>

                  ) : (
                    <Empty
                      title="Слоты не найдены"
                      text="Проверьте, что в базе создана доска и для неё добавлены слоты."
                    />
                  )}

                  <div className="board-foot">
                    <span>
                      {currentBoard?.name || 'Доска'}
                      {currentBoard
                        ? ` · ${currentBoard.rows} × ${currentBoard.cols}`
                        : ''}
                    </span>
                    <span>Выберите слот для подробностей <ChevronRight size={14}/></span>
                  </div>
                </section>

                <section className="panel placement-form">
                  <div>
                    <div className="eyebrow">NEW ADVERTISEMENT</div>
                    <h2>Новое рекламное размещение</h2>
                    <p className="muted">
                      Выбери любую начальную ячейку и размер области. Занятые клетки будут перекрыты, свободные — арендованы.
                    </p>
                  </div>

                  <div className="placement-fields">
                    <label>
                      Название объявления
                      <input
                        value={placementTitle}
                        onChange={e => setPlacementTitle(e.target.value)}
                        placeholder="Например, Магазин цветов"
                        maxLength={128}
                      />
                    </label>

                    <label>
                      Изображение объявления (JPG/JPEG, до 10 МБ)
                      <input
                        type="file"
                        accept=".jpg,.jpeg,image/jpeg"
                        onChange={e => {
                          const file = e.target.files?.[0] || null;
                          if (file && file.size > 10 * 1024 * 1024) {
                            toast('Размер изображения не должен превышать 10 МБ', 'error');
                            e.target.value = '';
                            setPlacementImage(null);
                            return;
                          }
                          if (file && file.type && file.type !== 'image/jpeg') {
                            toast('Можно загрузить только JPG/JPEG', 'error');
                            e.target.value = '';
                            setPlacementImage(null);
                            return;
                          }
                          setPlacementImage(file);
                        }}
                      />
                      {placementImage && (
                        <small className="muted">Выбрано: {placementImage.name}</small>
                      )}
                    </label>

                    <label>
                      Ширина, ячеек
                      <input
                        type="number"
                        min="1"
                        max="10"
                        value={placementWidth}
                        onChange={e => setPlacementWidth(Math.max(1, Math.min(10, Number(e.target.value))))}
                      />
                    </label>

                    <label>
                      Высота, ячеек
                      <input
                        type="number"
                        min="1"
                        max="10"
                        value={placementHeight}
                        onChange={e => setPlacementHeight(Math.max(1, Math.min(10, Number(e.target.value))))}
                      />
                    </label>

                    <label>
                      Срок, дней
                      <input
                        type="number"
                        min="1"
                        max="365"
                        value={placementDays}
                        onChange={e => setPlacementDays(Math.max(1, Math.min(365, Number(e.target.value))))}
                      />
                    </label>

                    <label>
                      Цвет объявления
                      <input
                        type="color"
                        value={placementColor}
                        onChange={e => setPlacementColor(e.target.value)}
                      />
                    </label>
                  </div>

                  <div className="placement-actions">
                    <span>
                      {placementStart
                        ? `Начало: ${placementStart.rowNum}:${placementStart.colNum}`
                        : 'Нажми на любую клетку доски — свободную или занятую'}
                    </span>

                    <button
                      className="button button-primary"
                      onClick={createPlacement}
                      disabled={busy || !user || !placementStart}
                    >
                      {busy ? 'Обработка…' : 'Разместить объявление'}
                    </button>
                  </div>

                  {!user && (
                    <p className="muted">Для покупки размещения необходимо войти в аккаунт.</p>
                  )}
                </section>

                {selectedPlacement && (
                  <section className="panel selected-panel">
                    <div className="selected-title">
                      <div>
                        <div className="eyebrow">AD PLACEMENT · #{selectedPlacement.id}</div>
                        <h2>{selectedPlacement.title}</h2>
                      </div>

                      <button
                        className="icon-button"
                        onClick={() => setSelectedPlacement(null)}
                      >
                        <X size={18}/>
                      </button>
                    </div>

                    <div className="detail-grid">
                      <Detail
                        label="Размер"
                        value={`${selectedPlacement.width} × ${selectedPlacement.height}`}
                      />
                      <Detail
                        label="Начальная ячейка"
                        value={`${selectedPlacement.startRow}:${selectedPlacement.startCol}`}
                      />
                      <Detail
                        label="Сейчас занято клеток"
                        value={selectedPlacement.cells?.length ?? 0}
                      />
                      <Detail
                        label="Владелец"
                        value={selectedPlacement.userId}
                      />
                      <Detail
                        label="Статус"
                        value={statusLabel(selectedPlacement.status)}
                      />
                    </div>

                    <p className="muted">
                      Это объявление занимает {selectedPlacement.cells?.length ?? 0} ячеек.
                      Чтобы перекрыть только часть, выберите нужную клетку на доске,
                      задайте размер новой области и нажмите «Разместить объявление».
                    </p>
                  </section>
                )}

                {selected && (
                  <section className="panel selected-panel">
                    <div className="selected-title">
                      <div>
                        <div className="eyebrow">SLOT DETAILS · #{selected.id}</div>
                        <h2>Ячейка {selected.rowNum}:{selected.colNum}</h2>
                      </div>

                      <button className="icon-button" onClick={() => setSelected(null)}>
                        <X size={18}/>
                      </button>
                    </div>

                    <div className="detail-grid">
                      <Detail
                        label="Статус"
                        value={
                          <span className={`status-tag ${(selected.status || 'free').toLowerCase()}`}>
                            {statusLabel(selected.status)}
                          </span>
                        }
                      />
                      <Detail label="Базовая цена" value={money(selected.basePrice)}/>
                      <Detail label="Вес позиции" value={selected.positionWeight ?? '—'}/>
                      <Detail label="Доска" value={selected.boardId}/>
                    </div>

                    {selectedAd && (
                      <div className="ad-preview">
                        <b>{selectedAd.title}</b>
                        <p>{selectedAd.content || 'Описание не указано'}</p>
                        {selectedAd.targetUrl && (
                          <a href={selectedAd.targetUrl} target="_blank" rel="noreferrer">
                            Перейти на сайт <ExternalLink size={13}/>
                          </a>
                        )}
                      </div>
                    )}

                    <div className="price-row">
                      <label>
                        Срок размещения, дней
                        <input
                          type="number"
                          min="1"
                          max="365"
                          value={days}
                          onChange={e => {
                            setDays(Math.max(1, Number(e.target.value)));
                            setPrice(null);
                          }}
                        />
                      </label>

                      <button
                        className="button button-secondary"
                        onClick={calculatePrice}
                        disabled={busy}
                      >
                        Рассчитать стоимость
                      </button>

                      {price !== null && (
                        <div className="price-result">
                          <span>Стоимость</span>
                          <b>{money(price)}</b>
                        </div>
                      )}
                    </div>

                    {!user && (
                      <div className="info-banner">
                        <CircleHelp size={17}/>
                        <span>
                          Войдите в систему, чтобы выполнять операции
                          с рекламными слотами.
                        </span>
                        <button onClick={() => setPage('auth')}>Войти</button>
                      </div>
                    )}
                  </section>
                )}
              </>
            )}

            {page === 'profile' && (
              <>
                <PageTitle
                  eyebrow="YOUR WORKSPACE"
                  title="Личный кабинет"
                  subtitle="Информация об аккаунте и текущем состоянии баланса."
                />

                <div className="profile-hero panel">
                  <div className="profile-avatar">
                    {user?.login?.slice(0, 1).toUpperCase()}
                  </div>

                  <div className="profile-main">
                    <h2>{user?.login}</h2>
                    <span className="role-tag">
                      {user?.role === 'ADMIN' ? 'Администратор' : 'Рекламодатель'}
                    </span>
                    <p>Пользователь #{user?.id} · с нами с {date(user?.createdAt)}</p>
                  </div>

                  <div className="profile-balance">
                    <span>Текущий баланс</span>
                    <b>{money(user?.balance)}</b>
                  </div>
                </div>

                <div className="stats-grid">
                  <Stat icon={Activity} label="Всего аренд" value={rentals.length}/>
                  <Stat icon={Wallet} label="Транзакций" value={transactions.length}/>
                  <Stat icon={Bell} label="Уведомлений" value={notifications.length}/>
                  <Stat
                    icon={Bell}
                    label="Непрочитанных"
                    value={notifications.filter(n => !n.isRead).length}
                  />
                </div>
              </>
            )}

            {page === 'rentals' && (
              <>
                <PageTitle
                  eyebrow="PLACEMENTS"
                  title="Мои аренды"
                  subtitle="История арендованных рекламных слотов."
                />

                <DataTable
                  columns={['ID', 'Слот', 'Начало', 'Окончание', 'Статус']}
                  rows={rentals.map(r => [
                    r.id,
                    `#${r.slotId}`,
                    date(r.startDate),
                    date(r.endDate),
                    <span className={`status-tag ${String(r.status).toLowerCase()}`}>
                      {statusLabel(r.status)}
                    </span>
                  ])}
                  empty="У вас пока нет аренд."
                />
              </>
            )}

            {page === 'finance' && <>
              <PageTitle
                eyebrow="ACCOUNTING"
                title="Финансы"
                subtitle="Баланс и история операций по вашему счёту."
              />

              <div className="finance-summary panel">
                <div className="finance-icon">
                  <Wallet size={22}/>
                </div>

                <div>
                  <span>Доступный баланс</span>
                  <b>{money(user?.balance)}</b>
                </div>
              </div>

              <section className="panel topup-panel">
                <h2>Пополнение баланса</h2>
                <p>Введите сумму, которую хотите зачислить на счёт.</p>

                <div className="topup-form">
                  <input
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={topUpAmount}
                    onChange={e => setTopUpAmount(e.target.value)}
                    placeholder="Сумма"
                  />

                  <button
                    className="button button-primary"
                    onClick={topUp}
                    disabled={busy}
                  >
                    {busy ? 'Пополнение…' : 'Пополнить'}
                  </button>
                </div>
              </section>

              <h2 className="section-title">История операций</h2>

              <DataTable
                columns={['Операция', 'Сумма', 'Баланс после', 'Дата']}
                rows={transactions.map(t => [
                  <span className="transaction-type">{t.type}</span>,
                  <span className={Number(t.amount) >= 0
                    ? 'amount-positive'
                    : 'amount-negative'}>
                    {Number(t.amount) > 0 ? '+' : ''}{money(t.amount)}
                  </span>,
                  money(t.balanceAfter),
                  date(t.createdAt)
                ])}
                empty="Транзакций пока нет."
              />
            </>}

            {page === 'notifications' && (
              <>
                <PageTitle
                  eyebrow="INBOX"
                  title="Уведомления"
                  subtitle="События, связанные с вашими рекламными размещениями."
                />

                <div className="notification-list">
                  {notifications.length ? (
                    notifications.map(n => (
                      <div
                        className={`notification-item panel ${!n.isRead ? 'unread' : ''}`}
                        key={n.id}
                      >
                        <div className="notification-icon"><Bell size={17}/></div>

                        <div className="notification-body">
                          <div className="notification-meta">
                            <b>{n.type}</b>
                            <span>{date(n.createdAt)}</span>
                          </div>
                          <p>
                            {n.payload
                              ? JSON.stringify(n.payload)
                              : 'Новое уведомление'}
                          </p>
                        </div>

                        {!n.isRead && (
                          <button
                            className="button button-secondary button-small"
                            onClick={() => markRead(n.id)}
                          >
                            Отметить прочитанным
                          </button>
                        )}
                      </div>
                    ))
                  ) : (
                    <Empty
                      title="Уведомлений нет"
                      text="Когда произойдёт важное событие, оно появится здесь."
                    />
                  )}
                </div>
              </>
            )}

            {page === 'admin' && (
              <>
                <PageTitle
                  eyebrow="CONTROL CENTER"
                  title="Администрирование"
                  subtitle="Сводка системы и административные операции."
                />

                <div className="stats-grid">
                  <Stat icon={Shield} label="Пользователей" value={users.length}/>
                  <Stat icon={Activity} label="Перекрытий" value={overlaps.length}/>
                  <Stat icon={CircleHelp} label="Жалоб" value={reports.length}/>
                  <Stat icon={Bell} label="Уведомлений" value={notifications.length}/>
                </div>

                <section className="panel admin-action">
                  <div>
                    <h2>Обслуживание системы</h2>
                    <p>
                      Запустить предусмотренную backend функцию
                      автоосвобождения просроченных слотов.
                    </p>
                  </div>

                  <button className="button button-primary" onClick={releaseExpired}>
                    <RefreshCw size={15}/> Освободить просроченные
                  </button>
                </section>

                <h2 className="section-title">Пользователи</h2>

                <DataTable
                  columns={['ID', 'Логин', 'Роль', 'Баланс', 'Создан']}
                  rows={users.map(u => [
                    u.id,
                    u.login,
                    u.role,
                    money(u.balance),
                    date(u.createdAt)
                  ])}
                  empty="Нет данных о пользователях."
                />

                <h2 className="section-title">Жалобы</h2>

                <DataTable
                  columns={['ID', 'Автор', 'Объявление', 'Причина', 'Статус']}
                  rows={reports.map(r => [
                    r.id,
                    r.reporterId,
                    r.adId,
                    r.reason,
                    statusLabel(r.status)
                  ])}
                  empty="Жалоб пока нет."
                />

                <h2 className="section-title">Последние перекрытия</h2>

                <DataTable
                  columns={['ID', 'Слот', 'Старая аренда', 'Новая аренда', 'Коэффициент']}
                  rows={overlaps.map(o => [
                    o.id,
                    o.slotId,
                    o.oldRentalId,
                    o.newRentalId,
                    `× ${o.coefficient}`
                  ])}
                  empty="Перекрытий пока нет."
                />
              </>
            )}
          </div>

          <footer className="footer">
            <span>© 2026 AdBoard · Онлайн рекламная спонсорская доска</span>
            <span>REST API · Spring Boot · PostgreSQL</span>
          </footer>
        </main>

        {notice && (
          <div className={`toast ${notice.type}`}>
            <span>{notice.type === 'error' ? '!' : '✓'}</span>
            {notice.message}
            <button onClick={() => setNotice(null)}>
              <X size={15}/>
            </button>
          </div>
        )}
      </div>
    );
  }

  function Stat({ icon: Icon, label, value, tone = '' }) {
    return (
      <div className="stat-card">
        <div className={`stat-icon ${tone}`}>
          <Icon size={18}/>
        </div>
        <div>
          <span>{label}</span>
          <b>{value}</b>
        </div>
      </div>
    );
  }

  function PageTitle({ eyebrow, title, subtitle }) {
    return (
      <div className="page-heading">
        <div>
          <div className="eyebrow">{eyebrow}</div>
          <h1>{title}</h1>
          <p className="muted">{subtitle}</p>
        </div>
      </div>
    );
  }

  function Detail({ label, value }) {
    return (
      <div className="detail-item">
        <span>{label}</span>
        <b>{value}</b>
      </div>
    );
  }

  function Empty({ title, text }) {
    return (
      <div className="empty-state">
        <div className="empty-icon"><Grid2X2 size={20}/></div>
        <b>{title}</b>
        <p>{text}</p>
      </div>
    );
  }

  function DataTable({ columns, rows, empty }) {
    return (
      <div className="panel table-panel">
        {rows.length ? (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>{columns.map(c => <th key={c}>{c}</th>)}</tr>
              </thead>
              <tbody>
                {rows.map((row, i) => (
                  <tr key={i}>
                    {row.map((cell, j) => <td key={j}>{cell}</td>)}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <Empty
            title={empty}
            text="Данные появятся здесь после выполнения операций."
          />
        )}
      </div>
    );
  }

  createRoot(document.getElementById('root')).render(
    <React.StrictMode>
      <App/>
    </React.StrictMode>
  );
