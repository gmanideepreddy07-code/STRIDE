alter table stride_private.comparison
    drop constraint comparison_metric_check,
    drop constraint comparison_amount_check,
    add constraint comparison_metric_check check (metric in
      ('sleep','exercise','pulse','xp','deep','light','rem','awake','steps','distance','floors',
       'load','z1','z2','z3','z4','z5','bpm','hrv','oxygen','resp','vo2')),
    add constraint comparison_amount_check check (amount between 0 and
      case metric when 'distance' then 2000000 when 'steps' then 250000
      when 'load' then 7500 when 'oxygen' then 100 when 'floors' then 10000
      else 1500 end);
