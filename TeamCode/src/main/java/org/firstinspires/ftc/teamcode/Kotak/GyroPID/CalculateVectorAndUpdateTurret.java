//import com.pedropathing.math.MathFunctions;
//import com.pedropathing.math.Vector;
//
//import org.firstinspires.ftc.teamcode.Kotak.GyroPID.ShooterConstants;
//
////robot heading это куда робот смотрит
//private Vector CalculateVectorAndUpdateTurret(double robotHeading) {
//    double g = 32.174*12; // гравитация в инчах/сек^2
//
//    //короче х это расстояние от робота до гола
//    double x = robotToGoalVector.getMagnitude()- ShooterConstants.PASS_THROUGHT_POINT_RADIUS;
//    double y = ShooterConstants.SCORE_HEIGHT;
//    double a = ShooterConstants.SCORE_ANGLE;
//
//    //это расчет тип данные тут нужны ток шутера мин макс углы, это новые переменные объявляю
//    //угол направляшки
//    double hood_Angle = MathFunctions.clamp (Math.atan(2*y/x)-Math.tan(a), ShooterConstants.MAX_HOOD_ANGLE, ShooterConstants.MIN_HOOD_ANGLE);
//    // это типо выходная скорость мяча которая должна быть
//    double flywheelSpeed = Math.sqrt(g*x*x/(2*Math.pow(Math.cos(hood_Angle), 2)*(x*Math.tan(hood_Angle)-y)));
//
//
//
//    ///  ----------------------------------------------------------------------------------------------------------------------------------------------------------------
//
//    //потом какая то хуета я нихуя не понял что переписывать но крч
////тебе надо самому найти значение скоростей именно РОБОТА перпендикулярной голу и параллельно голу
////в видео находят через косинусы и синусы углов, я хуй его как пискать в коде, спроси у меня я поидее пон как через какие углы он делал
//    double v_parallel= ??; //тангенциальная скорость
//    double v_perpendicular= ??; // радиальная скорость
//
//    //теперь я снова понимаю что происходит
//    double vy= flywheelSpeed*Math.sin(hood_Angle);
//    double time = x/(flywheelSpeed*Math.cos(hood_Angle));
//    double vry= x/time + v_perpendicular;
//    double nry = Math.sqrt(vy*vy + v_parallel*v_parallel);
//    double ndy = nry*time;
//
//    //исапользуя все выше он пересчитывает значения
//    hood_Angle= MathFunctions.clamp(Math.atan(vy/nry), ShooterConstants.MAX_HOOD_ANGLE, ShooterConstants.MIN_HOOD_ANGLE);
//    flywheelSpeed = Math.sqrt(g*ndy*ndy/(2*Math.pow(Math.cos(hood_Angle), 2)*(ndy*Math.tan(hood_Angle)-y)));
//
//    //он турель обновляет
//    //первое я хуй его что это но догадываю.сь короче угол смещения турели вроде
//    double turretVelCompOffset= Math.atan(v_parallel/vry);
//    //тут догадок нетуц (
//    double turretAngle = ??;
//}
//
