(function () {
    'use strict';

    if (window.Lampa && Lampa.Manifest) {
        Lampa.Manifest.plugins = {
            type: 'other',
            version: '3.0.0',
            name: 'HD VideoBox Classic UI',
            description: 'Максимально близкая стилизованная оболочка под HD VideoBox Plus',
            component: 'hdvbox_theme'
        };
    }

    function applyHdvboxV3() {
        var styleId = 'hdvbox-v3-theme';
        if (document.getElementById(styleId)) return;

        var css = `
            /* 1. Строгий фон без размытия и подложек */
            body, .background, .wrap__left, .selectbox__body, .settings__body {
                background-color: #111111 !important;
                background-image: none !important;
            }
            .background__one, .background__two, .full-start__background {
                display: none !important;
            }

            /* 2. Классическая верхняя шапка (AppBar) с зеленой линией */
            .head {
                background-color: #181818 !important;
                border-bottom: 2px solid #2e7d32 !important;
                box-shadow: 0 2px 8px rgba(0,0,0,0.6) !important;
            }
            /* Скрываем лишний визуальный шум в шапке (колокольчик, профиль, вещание) */
            .head__action.open--notice,
            .head__action.open--profile,
            .head__action.open--broadcast,
            .items-line__more {
                display: none !important;
            }

            /* 3. Боковое меню в стиле Material Dark */
            .wrap__left {
                border-right: 1px solid #222222 !important;
            }
            .menu__item {
                border-radius: 0 !important;
                margin-bottom: 2px !important;
            }
            .menu__item.focus,
            .menu__item.traverse,
            .selectbox-item.focus,
            .settings-param.focus {
                background-color: #1b2e1e !important;
                color: #4CAF50 !important;
                border-left: 4px solid #4CAF50 !important;
            }
            .menu__item.focus .menu__ico svg,
            .menu__item.traverse .menu__ico svg {
                fill: #4CAF50 !important;
            }

            /* 4. Карточки-плитки как в HD VideoBox (единый прямоугольный блок) */
            .card {
                width: 11.2em !important; /* Чуть компактнее, чтобы влезало больше в ряд */
                margin-right: 0.9em !important;
                background-color: #1c1c1c !important;
                border-radius: 3px !important;
                padding-bottom: 0.5em !important;
                box-shadow: 0 2px 5px rgba(0,0,0,0.5) !important;
                transition: transform 0.15s ease !important;
            }
            .card__view {
                border-radius: 3px 3px 0 0 !important;
                margin-bottom: 0.4em !important;
            }
            .card__img {
                border-radius: 3px 3px 0 0 !important;
            }

            /* 5. Ярко-зеленая рамка фокуса (исправлено для новой Lampa) */
            .card.focus .card__view::after,
            .card.hover .card__view::after,
            .card.focus::after {
                content: '' !important;
                position: absolute !important;
                top: 0; left: 0; right: 0; bottom: 0;
                border: 3px solid #4CAF50 !important;
                border-radius: 3px !important;
                box-shadow: 0 0 14px rgba(76, 175, 80, 0.65) !important;
                pointer-events: none !important;
            }
            .card.focus {
                background-color: #222b23 !important;
            }

            /* 6. Текст названия и года внутри нижней плашки плитки */
            .card__title {
                padding: 0 0.5em !important;
                font-size: 0.95em !important;
                font-weight: 500 !important;
                color: #f0f0f0 !important;
                white-space: nowrap !important;
                overflow: hidden !important;
                text-overflow: ellipsis !important;
            }
            .card__age {
                padding: 0 0.55em !important;
                font-size: 0.8em !important;
                color: #8bc34a !important; /* Светло-зеленый год выпуска */
                background: transparent !important;
                position: static !important;
            }

            /* 7. Компактные бейджи качества и рейтинга */
            .card__quality {
                background-color: #388E3C !important;
                color: #ffffff !important;
                border-radius: 2px !important;
                font-size: 0.75em !important;
                padding: 0.2em 0.45em !important;
                top: 0.4em !important;
                left: 0.4em !important;
                bottom: auto !important;
            }
            .card__vote {
                background-color: rgba(18, 18, 18, 0.85) !important;
                color: #4CAF50 !important;
                border: 1px solid #2e7d32 !important;
                border-radius: 2px !important;
                font-size: 0.8em !important;
                padding: 0.15em 0.4em !important;
                bottom: 0.4em !important;
                right: 0.4em !important;
            }

            /* 8. Заголовки категорий и кнопки в карточке фильма */
            .items-line__title {
                font-size: 1.25em !important;
                font-weight: 500 !important;
                color: #cccccc !important;
                border-left: 3px solid #4CAF50 !important;
                padding-left: 0.5em !important;
            }
            .full-start__button {
                border-radius: 3px !important;
                background-color: #222222 !important;
            }
            .full-start__button.focus {
                background-color: #4CAF50 !important;
                color: #ffffff !important;
            }
            .time-line > div,
            .player-panel__position {
                background-color: #4CAF50 !important;
            }
        `;

        var style = document.createElement('style');
        style.id = styleId;
        style.type = 'text/css';
        style.appendChild(document.createTextNode(css));
        document.head.appendChild(style);
    }

    if (window.appready) {
        applyHdvboxV3();
    } else {
        Lampa.Listener.follow('app', function (e) {
            if (e.type === 'ready') applyHdvboxV3();
        });
    }
})();
