(function () {
    'use strict';

    function applyHdvboxGreenTheme() {
        var styleId = 'hdvbox-green-theme';
        if (document.getElementById(styleId)) return;

        var css = `
            /* 1. Глубокий черно-графитовый фон без размытия и картинок */
            body, .background, .wrap__left, .head, .selectbox__body, .settings__body {
                background-color: #121212 !important;
                background-image: none !important;
            }

            .background__one, .background__two, .full-start__background {
                display: none !important;
            }

            /* 2. Строгие прямоугольные постеры */
            .card__img, .card__view, .full-start__poster img {
                border-radius: 3px !important;
            }

            /* 3. Фирменная зеленая рамка фокуса для пульта */
            .card.focus .card__view::after,
            .selector.focus::after,
            .full-start__button.focus::after {
                border: 3px solid #4CAF50 !important;
                border-radius: 4px !important;
                box-shadow: 0 0 12px rgba(76, 175, 80, 0.45) !important;
            }

            /* 4. Зеленые акценты в боковом меню и активных элементах */
            .menu__item.focus,
            .menu__item.traverse,
            .selectbox-item.focus,
            .settings-param.focus {
                background-color: #1e2b1f !important;
                color: #4CAF50 !important;
                border-left: 4px solid #4CAF50 !important;
            }

            .menu__item.focus .menu__ico svg,
            .menu__item.traverse .menu__ico svg {
                fill: #4CAF50 !important;
            }

            /* 5. Кнопки запуска и прогресс просмотра в зеленом цвете */
            .full-start__button.focus {
                background-color: #4CAF50 !important;
                color: #ffffff !important;
            }

            .time-line > div,
            .player-panel__position {
                background-color: #4CAF50 !important;
            }

            /* 6. Компактные бейджи качества и шрифты */
            .card__title {
                font-size: 1.05em !important;
                font-weight: 500 !important;
                color: #e0e0e0 !important;
            }

            .card__quality {
                background-color: #2e7d32 !important;
                color: #ffffff !important;
                border-radius: 2px !important;
                font-weight: bold !important;
            }
        `;

        var style = document.createElement('style');
        style.id = styleId;
        style.type = 'text/css';
        style.appendChild(document.createTextNode(css));
        document.head.appendChild(style);
    }

    if (window.appready) {
        applyHdvboxGreenTheme();
    } else {
        Lampa.Listener.follow('app', function (e) {
            if (e.type === 'ready') applyHdvboxGreenTheme();
        });
    }
})();
