<?php
// esta página só abre pelo index.php
if (!defined('PELO_INDEX')) {
    exit;
}

Auth::logout();

irPara('index.php');